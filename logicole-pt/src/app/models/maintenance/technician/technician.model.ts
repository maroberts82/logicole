import {JobClassRef} from './job-class-ref.model';
import {TechnicianNode} from './technician-node.model';
import {Note} from '@lc-app-models';
import {UserProfileRef} from '../../user-profile-ref.model';

export class Technician {
  public id: string;
  public pkiDn: string;
  public jobClassRef: JobClassRef;
  public employeeType: string;
  public userProfileRefs: UserProfileRef[] = [];
  public technicianNodes: TechnicianNode[] = [];
  public rankGrade: string;
  public title: string;
  public email: string;
  public workPhoneNumber: string;
  public fullName: string;
  public notes: Array<Note> = new Array<Note>();

  constructor(obj?: Technician) {
    this.id = obj && obj.id;
    this.pkiDn = obj && obj.pkiDn;
    this.jobClassRef = obj && obj.jobClassRef;
    this.employeeType = obj && obj.employeeType;
    this.userProfileRefs = obj && obj.userProfileRefs || [];
    this.technicianNodes = obj && obj.technicianNodes || [];
    this.rankGrade = obj && obj.rankGrade;
    this.title = obj && obj.title;
    this.email = obj && obj.email;
    this.workPhoneNumber = obj && obj.workPhoneNumber;
    this.fullName = obj && obj.fullName;
    this.notes = obj && obj.notes || new Array<Note>();
  }

}
