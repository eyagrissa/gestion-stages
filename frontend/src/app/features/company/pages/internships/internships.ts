import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InternshipService, InternshipRecord } from '../../../../core/internship/internship.service';

@Component({selector:'app-company-internships',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./internships.html',styleUrl:'./internships.scss'})
export class CompanyInternships implements OnInit{
 private service=inject(InternshipService);items:InternshipRecord[]=[];loading=true;error='';message='';supervisor='';
 ngOnInit(){this.load()}
 load(){this.loading=true;this.service.getCompanyRecords().subscribe({next:d=>{this.items=d;this.loading=false},error:e=>{this.error=e.error?.message||'Impossible de charger les stages.';this.loading=false}})}
 assign(item:InternshipRecord){if(!this.supervisor.trim())return;this.error='';this.message='';this.service.assignSupervisor(item.id,{academicSupervisor:this.supervisor.trim()}).subscribe({next:()=>{this.message='Encadrant pédagogique assigné.';this.supervisor='';this.load()},error:e=>this.error=e.error?.message||'Impossible d’assigner l’encadrant.'})}
}
