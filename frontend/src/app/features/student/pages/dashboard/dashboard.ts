import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { StudentService, StudentDashboard } from '../../../../core/student/student.service';
import { InternshipService, InternshipRecord } from '../../../../core/internship/internship.service';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class StudentDashboardComponent implements OnInit {
  private studentService = inject(StudentService);
  private internshipService = inject(InternshipService);

  dashboard: StudentDashboard | null = null;
  myStage: InternshipRecord | null = null;
  loading = true;
  error = '';

  ngOnInit(): void {
    this.load();
  }

  get acceptanceRate(): number {
    if (!this.dashboard || !this.dashboard.totalApplications) return 0;
    return Math.round((this.dashboard.acceptedApplications / this.dashboard.totalApplications) * 100);
  }

  load(): void {
    this.loading = true;
    this.studentService.getDashboard().subscribe({
      next: data => {
        this.dashboard = data;
        this.loading = false;
      },
      error: () => {
        this.error = 'Impossible de charger le tableau de bord.';
        this.loading = false;
      }
    });
    this.internshipService.getMyRecord().subscribe({
      next: r => (this.myStage = r),
      error: () => (this.myStage = null)
    });
  }
}
