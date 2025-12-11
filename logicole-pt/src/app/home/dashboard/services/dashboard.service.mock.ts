import {EquipRecordDashboardInfo} from '../models/equip-record-dashboard-info';
import {EquipRequestDashboardInfo} from '../models/equip-request-dashboard-info';
import {RealPropertyDashboardInfo} from '../models/real-property-dashboard-info';
import {InvitationDashboardInfo} from '../models/invitation-dashboard-info';
import {Observable, of} from 'rxjs';
import {AbiCatalogStatistics} from '../../jmlfdc-admin/abi-management/models/abi-catalog-statistics.model';
import {UserRequestDashboardInfo} from '../models/user-request-dashboard-info';
import {UserDashboardInfo} from '../models/user-dashboard-info';
import {ClassificationRequestDashboardInfo} from '../models/classification-request-dashboard-info';
import {SpaceDashboardInfo} from '../models/space-dashboard-info';
import {DrawingDashboardInfo} from '../models/drawing-dashboard-info';
import {WorkOrderDashboardInfo} from '../models/work-order-dashboard-info';
import {SectionDashboardInfo} from '../models/section-dashboard-info';
import {ProjectDashboardInfo} from '../models/project-dashboard-info';
import {RequirementDashboardInfo} from '../models/requirement-dashboard-info';
import {MedicalEquipmentWorkOrderDashboardInfo} from '../models/medical-equipment-work-order-dashboard-info';
import {AssemblageManagementStats} from '../models/assemblage-management-stats';

export class DashboardServiceMock {

  public userRequestStats: UserRequestDashboardInfo = new UserRequestDashboardInfo();
  public profileStats: UserDashboardInfo = new UserDashboardInfo();
  public equipRecStats: EquipRecordDashboardInfo = new EquipRecordDashboardInfo();
  public equipReqStats: EquipRequestDashboardInfo = new EquipRequestDashboardInfo();
  public realPropertyStats: RealPropertyDashboardInfo = new RealPropertyDashboardInfo();
  public spaceStats: SpaceDashboardInfo = new SpaceDashboardInfo();
  public invitationStats: InvitationDashboardInfo = new InvitationDashboardInfo();
  public classificationRequestStats: ClassificationRequestDashboardInfo = new ClassificationRequestDashboardInfo();
  public drawingStats: DrawingDashboardInfo = new DrawingDashboardInfo();
  public workOrderStats: WorkOrderDashboardInfo = new WorkOrderDashboardInfo();
  public sectionStats: SectionDashboardInfo = new SectionDashboardInfo();
  public projectStats: ProjectDashboardInfo = new ProjectDashboardInfo();
  public requirementStats: RequirementDashboardInfo = new RequirementDashboardInfo();
  public medicalEquipmentWorkOrderStats: MedicalEquipmentWorkOrderDashboardInfo = new MedicalEquipmentWorkOrderDashboardInfo();
  public assemblageManagementStats: AssemblageManagementStats = new AssemblageManagementStats();

  constructor() {
  }

  public getUserRequestDashboardStats() {
    this.userRequestStats = new UserRequestDashboardInfo();
    this.userRequestStats.preSubmittalRequests = 1;
    this.userRequestStats.sentToSupervisorForReworkRequests = 1;
    this.userRequestStats.withdrawnFromAccessManagerRequests = 1;
    this.userRequestStats.sentToAccessManagerForReviewRequests = 1;
    this.userRequestStats.withdrawnFromCandidateRequests = 1;
    this.userRequestStats.sentToCandidateForCompletionRequests = 1;
    this.userRequestStats.requirementVerificationRequests = 1;
    this.userRequestStats.approvedRequests = 1;
    this.userRequestStats.rejectedRequests = 1;
    this.userRequestStats.activatedRequests = 1;
    this.userRequestStats.cancelledRequests = 1;
    this.userRequestStats.totalRequests = 12;
    return of(this.userRequestStats);
  }

  public getUserDashboardStats() {
    this.profileStats = new UserDashboardInfo();
    this.profileStats.totalUsers = 1;
    this.profileStats.pendingUsers = 1;
    this.profileStats.relockedUsers = 1;
    this.profileStats.lockedUsers = 1;
    this.profileStats.inactiveUsers = 1;
    this.profileStats.expiredUsers = 1;
    this.profileStats.activeUsers = 1;
    this.profileStats.almostExpiringUsers = 1;
    return of(this.profileStats);
  }

  public getEquipRecDashboardStats() {
    this.equipRecStats = new EquipRecordDashboardInfo();
    this.equipRecStats.totalCost = 1.00;
    this.equipRecStats.accountableRecords = 1;
    this.equipRecStats.activeRecords = 1;
    this.equipRecStats.maintenanceRequiredRecords = 1;
    return of(this.equipRecStats);
  }

  public getEquipRequestDashboardStats() {
    this.equipReqStats = new EquipRequestDashboardInfo();
    this.equipReqStats.underReviewQty = 1;
    this.equipReqStats.myOrganizationQty = 1;
    this.equipReqStats.myRequestsQty = 1;
    this.equipReqStats.actionRequiredQty = 1;
    return of(this.equipReqStats);
  }

  public getRealPropertyDashboardStats() {
    this.realPropertyStats = new RealPropertyDashboardInfo();
    this.realPropertyStats.activeFacilities = 1;
    this.realPropertyStats.historicEvalReq = 1;
    this.realPropertyStats.permitsExpiring = 1;
    this.realPropertyStats.permitsExpired = 1;
    this.realPropertyStats.inventoryDue = 1;
    return of(this.realPropertyStats);
  }

  public getSpaceDashboardStats() {
    this.spaceStats = new SpaceDashboardInfo();
    this.spaceStats.activeRooms = 1;
    this.spaceStats.totalSpaceArea = 1;
    this.spaceStats.vacantSpace = 1;
    this.spaceStats.auditsOverdue = 1;
    this.spaceStats.auditsExpiring = 1;
    return of(this.spaceStats);
  }

  public getDrawingDashboardStats() {
    this.drawingStats = new DrawingDashboardInfo();
    this.drawingStats.activeFloorsWithoutFloorPlans = 1;
    this.drawingStats.activeFloorsWithOutdatedDiscrepancies = 1;
    return of(this.drawingStats);
  }

  public getInvitationDashboardStats() {
    this.invitationStats = new InvitationDashboardInfo();
    this.invitationStats.pendingSingleInvitationProfiles = 1;
    this.invitationStats.expiredSingleInvitationProfiles = 1;
    this.invitationStats.totalSingleInvitationProfiles = 1;
    this.invitationStats.pendingGroupInvitationProfiles = 1;
    this.invitationStats.expiredGroupInvitationProfiles = 1;
    this.invitationStats.declinedGroupInvitationProfiles = 1;
    this.invitationStats.totalGroupInvitationProfiles = 1;
    return of(this.invitationStats);
  }

  public getAbiManagementDashboardStats() {
    return of(new AbiCatalogStatistics());
  }

  public getClassificationRequestDashboardStats() {
    this.classificationRequestStats = new ClassificationRequestDashboardInfo();
    return of(this.classificationRequestStats);
  }

  public getWorkOrderDashboardStats() {
    this.workOrderStats = new WorkOrderDashboardInfo();
    this.workOrderStats.workLoadForNextMonth = 1;
    this.workOrderStats.startOfWorkLoadMonth = new Date();
    return of(this.workOrderStats);
  }

  public getSectionDashboardStats() {
    this.sectionStats = new SectionDashboardInfo();
    this.sectionStats.activeSections = 1;
    this.sectionStats.sectionsLinkedToBuilder = 1;
    this.sectionStats.sectionsNotLinkedToBuilder = 1;
    return of(this.sectionStats);
  }

  public getProjectDashboardStats() {
    this.projectStats = new ProjectDashboardInfo();
    this.projectStats.projectActionRequiredDue = 1;
    this.projectStats.projectProjectedMilestoneDue = 1;
    return of(this.projectStats);
  }

  public getRequirementDashboardStats() {
    this.requirementStats = new RequirementDashboardInfo();
    this.requirementStats.requirementActionRequiredDue = 1;
    this.requirementStats.actionRequiredQty = 1;
    return of(this.requirementStats);
  }

  public getMedicalEquipmentWorkOrderDashboardStats(): Observable<MedicalEquipmentWorkOrderDashboardInfo> {
    this.medicalEquipmentWorkOrderStats = new MedicalEquipmentWorkOrderDashboardInfo();
    this.medicalEquipmentWorkOrderStats.acceptanceWorkOrderSize = 1;
    return of(this.medicalEquipmentWorkOrderStats);
  }

  public getAssemblageDashboardStats() {
    this.assemblageManagementStats = new AssemblageManagementStats();
    this.assemblageManagementStats.buildControlNumberCount = 1;
    return of(this.assemblageManagementStats);
  }
}
