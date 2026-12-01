import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { InternshipService, InternshipRecord } from '../../../../core/internship/internship.service';

@Component({selector:'app-student-internship',standalone:true,imports:[CommonModule,FormsModule],templateUrl:'./internship.html',styleUrl:'./internship.scss'})
export class StudentInternship implements OnInit{
 private service=inject(InternshipService);record:InternshipRecord|null=null;studentInformation='';loading=true;error='';message='';
 ngOnInit(){this.load()}
 load(){this.loading=true;this.service.getMyRecord().subscribe({next:r=>{this.record=r;this.studentInformation=r.studentInformation||'';this.loading=false},error:e=>{this.error=e.status===404?'Aucun dossier de stage n’est encore créé.':(e.error?.message||'Impossible de charger le dossier.');this.loading=false}})}
 save(){if(!this.record)return;this.error='';this.message='';this.service.studentInformation(this.record.id,{studentInformation:this.studentInformation}).subscribe({next:r=>{this.record=r;this.message='Informations enregistrées.'},error:e=>this.error=e.error?.message||'Impossible d’enregistrer les informations.'})}
}
