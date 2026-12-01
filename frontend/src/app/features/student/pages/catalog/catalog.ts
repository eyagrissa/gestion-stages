import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { InternshipOfferService, OfferPage } from '../../../../core/offer/internship-offer.service';

@Component({ selector: 'app-student-catalog', standalone: true, imports: [CommonModule, FormsModule, RouterLink], templateUrl: './catalog.html', styleUrl: './catalog.scss' })
export class StudentCatalogComponent implements OnInit {
  private offerService = inject(InternshipOfferService);
  page: OfferPage | null = null;
  loading = true; error = '';
  keyword=''; company=''; location=''; internshipType=''; domain=''; duration=''; sort='recent'; pageNumber=0;

  ngOnInit(): void { this.load(); }
  load(): void {
    this.loading=true; this.error='';
    this.offerService.searchOffers({keyword:this.keyword,company:this.company,location:this.location,internshipType:this.internshipType,domain:this.domain,duration:this.duration,sort:this.sort==='title'?'title':'recent',page:this.pageNumber}).subscribe({
      next: data => { this.page=data; this.loading=false; }, error: () => { this.error='Impossible de charger les offres.'; this.loading=false; }
    });
  }
  reset(): void { this.keyword=''; this.company=''; this.location=''; this.internshipType=''; this.domain=''; this.duration=''; this.sort='recent'; this.pageNumber=0; this.load(); }
  go(page: number): void { if(this.page && page>=0 && page<this.page.totalPages){this.pageNumber=page;this.load();} }
}
