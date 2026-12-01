import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { StudentService, StudentDashboard } from '../../../../core/student/student.service';

@Component({
  selector: 'app-student-dashboard', standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.scss'
})
export class StudentDashboardComponent implements OnInit {
  private studentService = inject(StudentService);
  dashboard: StudentDashboard | null = null;
  loading = true;
  error = '';

  ngOnInit(): void { this.load(); }

  load(): void {
    this.loading = true;
    this.studentService.getDashboard().subscribe({
      next: data => { this.dashboard = data; this.loading = false; },
      error: () => { this.error = 'Impossible de charger le tableau de bord.'; this.loading = false; }
    });
  }
}
