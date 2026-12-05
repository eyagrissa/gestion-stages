
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  StudentService,
  StudentProfile
} from '../../../../core/student/student.service';

@Component({
  selector: 'app-student-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-profile.html',
  styleUrl: './student-profile.scss'
})
export class StudentProfileComponent implements OnInit {

  profile: StudentProfile = {
    id: 0,
    fullName: '',
    email: '',
    university: '',
    specialization: '',
    studyLevel: '',
    phone: '',
    cvUrl: '',
    linkedinUrl: '',
    githubUrl: ''
  };

  loading = true;
  saving = false;
  uploadingCv = false;
  successMessage = '';
  errorMessage = '';

  constructor(private studentService: StudentService) {}

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.loading = true;

    this.studentService.getMyProfile().subscribe({
      next: (data: StudentProfile) => {
        this.profile = data;
        this.loading = false;
      },
      error: (error: any) => {
        this.errorMessage =
          error.error?.message || 'Impossible de charger le profil.';
        this.loading = false;
      }
    });
  }

  uploadCv(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    this.successMessage = '';
    this.errorMessage = '';

    if (!file) return;

    const lowerName = file.name.toLowerCase();
    const validExt = lowerName.endsWith('.pdf') || lowerName.endsWith('.doc') || lowerName.endsWith('.docx');
    if (!validExt) {
      this.errorMessage = 'Veuillez sélectionner un fichier PDF ou Word (.doc, .docx).';
      input.value = '';
      return;
    }

    if (file.size > 10 * 1024 * 1024) {
      this.errorMessage = 'Le CV ne doit pas dépasser 10 Mo.';
      input.value = '';
      return;
    }

    this.uploadingCv = true;

    this.studentService.uploadCv(file).subscribe({
      next: (result) => {
        const updatedProfile = {
          ...this.profile,
          cvUrl: result.documentId
        };

        this.studentService.updateMyProfile(updatedProfile).subscribe({
          next: (data) => {
            this.profile = data;
            this.successMessage = 'CV téléversé et enregistré avec succès.';
            this.uploadingCv = false;
            input.value = '';
          },
          error: (error: any) => {
            this.errorMessage =
              error.error?.message ||
              'Le fichier a été téléversé, mais son association au profil a échoué.';
            this.uploadingCv = false;
            input.value = '';
          }
        });
      },
      error: (error: any) => {
        this.errorMessage =
          error.error?.message || 'Impossible de téléverser le CV.';
        this.uploadingCv = false;
        input.value = '';
      }
    });
  }

  saveProfile(): void {
    this.saving = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.studentService.updateMyProfile(this.profile).subscribe({
      next: (data: StudentProfile) => {
        this.profile = data;
        this.successMessage = 'Profil mis à jour avec succès !';
        this.saving = false;
      },
      error: (error: any) => {
        this.errorMessage =
          error.error?.message || 'Erreur lors de la sauvegarde.';
        this.saving = false;
      }
    });
  }
}
