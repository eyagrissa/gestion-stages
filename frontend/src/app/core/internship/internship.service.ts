import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type StageStatus = 'APPLICATION_ACCEPTED'|'INFORMATION_COMPLETED'|'SUPERVISOR_ASSIGNED'|'DIRECTOR_VALIDATED'|'DEFENSE_SCHEDULED'|'COMPLETED';

export interface InternshipRecord {
  id:number;
  applicationId:number;
  offerTitle:string;
  studentName:string;
  status:StageStatus;
  studentInformation:string;
  academicSupervisor:string;
  directorValidation:string;
  juryPresident:string;
  juryReporter:string;
  defenseDate:string;
  defenseLocation:string;
  finalDecision:string;
  createdAt:string;
  updatedAt:string;
}

export interface InternshipRecordRequest {
  studentInformation?:string;
  academicSupervisor?:string;
  directorValidation?:string;
  juryPresident?:string;
  juryReporter?:string;
  defenseDate?:string;
  defenseLocation?:string;
  finalDecision?:string;
}

@Injectable({providedIn:'root'})
export class InternshipService {
  private http=inject(HttpClient);
  private base='http://localhost:8080/api/internships';
  create(applicationId:number):Observable<InternshipRecord>{return this.http.post<InternshipRecord>(`${this.base}/from-application/${applicationId}`,{})}
  getMyRecord():Observable<InternshipRecord>{return this.http.get<InternshipRecord>(`${this.base}/me`)}
  studentInformation(id:number,request:InternshipRecordRequest):Observable<InternshipRecord>{return this.http.patch<InternshipRecord>(`${this.base}/${id}/student-information`,request)}
  assignSupervisor(id:number,request:InternshipRecordRequest):Observable<InternshipRecord>{return this.http.patch<InternshipRecord>(`${this.base}/${id}/supervisor`,request)}
  getCompanyRecords():Observable<InternshipRecord[]>{return this.http.get<InternshipRecord[]>(`${this.base}/company`)}
  getAdminRecords():Observable<InternshipRecord[]>{return this.http.get<InternshipRecord[]>(`${this.base}/admin`)}
  directorValidate(id:number,request:InternshipRecordRequest):Observable<InternshipRecord>{return this.http.patch<InternshipRecord>(`${this.base}/${id}/director-validation`,request)}
  scheduleDefense(id:number,request:InternshipRecordRequest):Observable<InternshipRecord>{return this.http.patch<InternshipRecord>(`${this.base}/${id}/defense`,request)}
  finalize(id:number,request:InternshipRecordRequest):Observable<InternshipRecord>{return this.http.patch<InternshipRecord>(`${this.base}/${id}/finalize`,request)}
}
