import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApplicationService, InternshipApplication } from '../../../../core/application/application.service';

@Component({selector:'app-student-applications',standalone:true,imports:[CommonModule],templateUrl:'./applications.html',styleUrl:'./applications.scss'})
export class StudentApplicationsComponent implements OnInit{
  private applications=inject(ApplicationService); items:InternshipApplication[]=[];loading=true;error='';message='';
  ngOnInit(){this.load()}
  load(){this.loading=true;this.applications.getMyApplications().subscribe({next:d=>{this.items=d;this.loading=false},error:()=>{this.error='Impossible de charger les candidatures.';this.loading=false}})}
  withdraw(item:InternshipApplication){if(!confirm('Retirer cette candidature ?'))return;this.applications.withdraw(item.id).subscribe({next:()=>{this.message='Candidature retirée.';this.load()},error:e=>this.error=e.error?.message||'Retrait impossible.'})}
  canWithdraw(item:InternshipApplication){return item.status==='PENDING'||item.status==='REVIEWING'}
}
