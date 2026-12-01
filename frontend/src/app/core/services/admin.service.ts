import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface AdminDashboard { totalUsers:number;totalStudents:number;totalCompanies:number;totalOffers:number;totalApplications:number;disabledUsers:number;recentUsers:any[] }
export interface AdminUser { id:number;fullName:string;email:string;role:'STUDENT'|'COMPANY'|'ADMIN';enabled:boolean;createdAt:string }
export interface AdminCompany { id:number;userId:number;companyName:string;industry:string;description:string;website:string;address:string;phone:string;logoUrl:string;verified:boolean }
export interface AdminOffer { id:number;companyId:number;companyName:string;title:string;description:string;domain:string;location:string;internshipType:string;duration:string;startDate:string;applicationDeadline:string;requiredSkills:string;published:boolean;createdAt:string;updatedAt:string }
export interface AdminApplication { id:number;studentId:number;studentName:string;studentEmail:string;offerId:number;offerTitle:string;companyName:string;coverLetter:string;cvUrl:string;status:string;appliedAt:string;updatedAt:string }

@Injectable({providedIn:'root'})
export class AdminService{
 private http=inject(HttpClient);private base='http://localhost:8080/api/admin';
 getDashboard():Observable<AdminDashboard>{return this.http.get<AdminDashboard>(`${this.base}/dashboard`)}
 getUsers():Observable<AdminUser[]>{return this.http.get<AdminUser[]>(`${this.base}/users`)}
 enableUser(id:number):Observable<AdminUser>{return this.http.patch<AdminUser>(`${this.base}/users/${id}/enable`,{})}
 disableUser(id:number):Observable<AdminUser>{return this.http.patch<AdminUser>(`${this.base}/users/${id}/disable`,{})}
 getCompanies():Observable<AdminCompany[]>{return this.http.get<AdminCompany[]>(`${this.base}/companies`)}
 verifyCompany(id:number):Observable<AdminCompany>{return this.http.patch<AdminCompany>(`${this.base}/companies/${id}/verify`,{})}
 unverifyCompany(id:number):Observable<AdminCompany>{return this.http.patch<AdminCompany>(`${this.base}/companies/${id}/unverify`,{})}
 getOffers():Observable<AdminOffer[]>{return this.http.get<AdminOffer[]>(`${this.base}/offers`)}
 publishOffer(id:number,published:boolean):Observable<AdminOffer>{return this.http.patch<AdminOffer>(`${this.base}/offers/${id}/${published?'publish':'unpublish'}`,{})}
 deleteOffer(id:number):Observable<void>{return this.http.delete<void>(`${this.base}/offers/${id}`)}
 getApplications():Observable<AdminApplication[]>{return this.http.get<AdminApplication[]>(`${this.base}/applications`)}
}
