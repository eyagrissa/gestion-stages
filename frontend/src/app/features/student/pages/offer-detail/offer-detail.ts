import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { InternshipOfferService, InternshipOfferResponse } from '../../../../core/offer/internship-offer.service';
import { ApplicationService } from '../../../../core/application/application.service';

@Component({ selector:'app-offer-detail',standalone:true,imports:[CommonModule,FormsModule,RouterLink],templateUrl:'./offer-detail.html',styleUrl:'./offer-detail.scss' })
export class OfferDetailComponent implements OnInit {
  private route=inject(ActivatedRoute); private offers=inject(InternshipOfferService); private applications=inject(ApplicationService);
  offer: InternshipOfferResponse|null=null; coverLetter=''; loading=true; applying=false; message=''; error='';
  ngOnInit(){const id=Number(this.route.snapshot.paramMap.get('id'));this.offers.getOffer(id).subscribe({next:data=>{this.offer=data;this.loading=false},error:()=>{this.error='Offre introuvable ou candidature fermée.';this.loading=false}})}
  apply(){if(!this.offer)return;this.applying=true;this.error='';this.message='';this.applications.apply(this.offer.id,this.coverLetter).subscribe({next:()=>{this.message='Candidature envoyée avec succès.';this.applying=false},error:(e)=>{this.error=e.error?.message||'Impossible d’envoyer la candidature.';this.applying=false}})}
}
