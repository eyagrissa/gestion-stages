import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { InternshipOfferService, InternshipOfferResponse } from '../../../../core/offer/internship-offer.service';
import { ApplicationService } from '../../../../core/application/application.service';
import { StudentService, StudentProfile } from '../../../../core/student/student.service';

@Component({
  selector: 'app-offer-detail',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './offer-detail.html',
  styleUrl: './offer-detail.scss'
})
export class OfferDetailComponent implements OnInit {
  private route = inject(ActivatedRoute);
  private offers = inject(InternshipOfferService);
  private applications = inject(ApplicationService);
  private studentService = inject(StudentService);

  offer: InternshipOfferResponse | null = null;
  profile: StudentProfile | null = null;
  studentSkillsInput = 'Angular, TypeScript, Spring Boot, SQL, Git';
  coverLetter = '';
  loading = true;
  applying = false;
  message = '';
  error = '';

  ngOnInit() {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.offers.getOffer(id).subscribe({
      next: data => {
        this.offer = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Offre introuvable ou candidature fermée.';
        this.loading = false;
      }
    });
    this.studentService.getMyProfile().subscribe({
      next: p => {
        this.profile = p;
        if (p.specialization) {
          this.studentSkillsInput = `${p.specialization}, ${this.studentSkillsInput}`;
        }
      },
      error: () => {}
    });
  }

  get compatibility(): { score: number; matched: string[]; missing: string[]; verdict: string } {
    if (!this.offer) return { score: 0, matched: [], missing: [], verdict: '' };
    const required = (this.offer.requiredSkills || '')
      .split(',')
      .map(s => s.trim())
      .filter(Boolean);
    const mine = this.studentSkillsInput
      .toLowerCase()
      .split(',')
      .map(s => s.trim())
      .filter(Boolean);

    const matched: string[] = [];
    const missing: string[] = [];

    for (const req of required) {
      const rLow = req.toLowerCase();
      if (mine.some(m => m.includes(rLow) || rLow.includes(m))) {
        matched.push(req);
      } else {
        missing.push(req);
      }
    }

    let score = required.length ? Math.round((matched.length / required.length) * 70) : 50;
    if (this.profile?.cvUrl) score += 20;
    if (this.profile?.specialization && this.offer.domain &&
        this.profile.specialization.toLowerCase().includes(this.offer.domain.toLowerCase().split(' ')[0])) {
      score += 10;
    }
    score = Math.min(100, Math.max(15, score));

    const verdict =
      score >= 75
        ? 'Excellente compatibilité ! Votre profil correspond fortement à cette offre.'
        : score >= 50
        ? 'Bonne compatibilité. Mettez en avant vos projets liés aux compétences demandées.'
        : 'Compatibilité modérée. Complétez votre CV et ajoutez les compétences clés ci-dessous.';

    return { score, matched, missing, verdict };
  }

  apply() {
    if (!this.offer) return;
    this.applying = true;
    this.error = '';
    this.message = '';
    this.applications.apply(this.offer.id, this.coverLetter).subscribe({
      next: () => {
        this.message = 'Candidature envoyée avec succès.';
        this.applying = false;
      },
      error: e => {
        this.error = e.error?.message || 'Impossible d’envoyer la candidature.';
        this.applying = false;
      }
    });
  }
}
