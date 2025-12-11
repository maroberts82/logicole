import {Injectable} from '@angular/core';
import {LoggerService} from '../../../services/logger/logger.service';
import {ProfileApiService} from '@lc-services/*';
import {map} from 'rxjs/operators';
import {UserDashboardInfo} from '../models/user-dashboard-info';
import {EquipmentRecordSearchService} from '../../equipment/equipment-records/services/equipment-record-search.service';
import {EquipRecordDashboardInfo} from '../models/equip-record-dashboard-info';
import {EquipRequestDashboardInfo} from '../models/equip-request-dashboard-info';
import {RealPropertyDashboardInfo} from '../models/real-property-dashboard-info';
import {FacilityApiService} from '../../real-property/services/facility-api.service';
import {InvitationDashboardInfo} from '../models/invitation-dashboard-info';
import {InvitationApiService} from '../../access/profile-management/services/invitation-api.service';
import {RequestApiService} from '../../equipment/equipment-requests/services/request-api.service';
import {AbiStagingManagementApiService} from '../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {UserRequestDashboardInfo} from '../models/user-request-dashboard-info';
import {UserRequestApiService} from '../../access/user-request-management/services/user-request-api.service';
import {ClassificationRequestApiService} from '../../asset/classification-request/services/classification-request-api.service';
import {ClassificationRequestDashboardInfo} from '../models/classification-request-dashboard-info';
import {SpaceDashboardInfo} from '../models/space-dashboard-info';
import {SpaceApiService} from '../../real-property/services/space-api.service';
import {DrawingDashboardInfo} from '../models/drawing-dashboard-info';
import {FloorPlanApiService} from '../../../services/floor-plan-api.service';
import {WorkOrderDashboardInfo} from '../models/work-order-dashboard-info';
import {WorkOrdersApiService} from '../../work-orders/services/work-orders-api.service';
import {SectionDashboardInfo} from '../models/section-dashboard-info';
import {SectionApiService} from '../../real-property/services/section-api.service';
import {Observable} from 'rxjs';
import {ProjectDashboardInfo} from '../models/project-dashboard-info';
import {ProjectApiService} from '../../real-property/services/project-api.service';
import {RequirementDashboardInfo} from '../models/requirement-dashboard-info';
import {RequirementsApiService} from '../../real-property/services/requirements-api.service';
import {MedicalEquipmentWorkOrderDashboardInfo} from '../models/medical-equipment-work-order-dashboard-info';
import {MedicalEquipmentWorkOrderApiService} from '../../work-orders/medical-equipment/services/medical-equipment-work-order-api.service';
import {AssemblageManagementStats} from '../models/assemblage-management-stats';
import {AssemblageApiService} from '../../assemblage/services/assemblage-api.service';

@Injectable()
export class DashboardService {

  private serviceName: string = 'Dashboard Service';
  public profileStats: UserDashboardInfo = new UserDashboardInfo();
  public equipRecStats: EquipRecordDashboardInfo = new EquipRecordDashboardInfo();
  public equipReqStats: EquipRequestDashboardInfo = new EquipRequestDashboardInfo();
  public realPropertyStats: RealPropertyDashboardInfo = new RealPropertyDashboardInfo();
  public spaceStats: SpaceDashboardInfo = new SpaceDashboardInfo();
  public invitationStats: InvitationDashboardInfo = new InvitationDashboardInfo();
  public userRequestStats: UserRequestDashboardInfo = new UserRequestDashboardInfo();
  public classificationRequestStats: ClassificationRequestDashboardInfo = new ClassificationRequestDashboardInfo();
  public drawingStats: DrawingDashboardInfo = new DrawingDashboardInfo();
  public workOrderStats: WorkOrderDashboardInfo = new WorkOrderDashboardInfo();
  public sectionStats: SectionDashboardInfo = new SectionDashboardInfo();
  public projectStats: ProjectDashboardInfo = new ProjectDashboardInfo();
  public requirementStats: RequirementDashboardInfo = new RequirementDashboardInfo();
  public medicalEquipmentWorkOrderStats: MedicalEquipmentWorkOrderDashboardInfo = new MedicalEquipmentWorkOrderDashboardInfo();
  public assemblageManagementStats: AssemblageManagementStats = new AssemblageManagementStats();

  constructor(private abiStagingManagementService: AbiStagingManagementApiService,
              private floorPlanApiService: FloorPlanApiService,
              private equipmentRecordSearchService: EquipmentRecordSearchService,
              private equipmentRequestApiService: RequestApiService,
              private facilityApiService: FacilityApiService,
              private invitationApiService: InvitationApiService,
              private logger: LoggerService,
              private profileApiService: ProfileApiService,
              private classificationApiService: ClassificationRequestApiService,
              private spaceApiService: SpaceApiService,
              private sectionApiService: SectionApiService,
              private userRequestApiService: UserRequestApiService,
              private workOrdersApiService: WorkOrdersApiService,
              private projectApiService: ProjectApiService,
              private medicalEquipmentWorkOrdersApiService: MedicalEquipmentWorkOrderApiService,
              private requirementsApiService: RequirementsApiService,
              private assemblageApiService: AssemblageApiService) {
    this.logger.debug(`${this.serviceName} - Start'`);
  }

  public getEquipRecDashboardStats() {
    this.equipRecStats = new EquipRecordDashboardInfo();
    return this.equipmentRecordSearchService.getEquipRecordDashboardStats().pipe(
      map((response: EquipRecordDashboardInfo) => {
        this.equipRecStats = response;
      })
    );
  }

  public getEquipRequestDashboardStats() {
    this.equipReqStats = new EquipRequestDashboardInfo();
    return this.equipmentRequestApiService.getEquipRequestDashboardInfo().pipe(
      map((response: EquipRequestDashboardInfo) => {
        this.equipReqStats = response;
      })
    );
  }

  public getAbiManagementDashboardStats() {
    return this.abiStagingManagementService.getStatistics();
  }

  public getUserRequestDashboardStats() {
    return this.userRequestApiService.getUserRequestDashboardStats().pipe(
      map((response: UserRequestDashboardInfo) => {
        this.userRequestStats = response;
      })
    );
  }

  public getUserDashboardStats(managedBy: string) {
    this.profileStats = new UserDashboardInfo();
    return this.profileApiService.getUserDashboardStats(managedBy).pipe(
      map((response: UserDashboardInfo) => {
        this.profileStats = response;
      })
    );
  }

  public getRealPropertyDashboardStats() {
    this.realPropertyStats = new RealPropertyDashboardInfo();
    return this.facilityApiService.getRealPropertyDashboardStats().pipe(
      map((response: RealPropertyDashboardInfo) => {
        this.realPropertyStats = response;
      })
    );
  }

  public getSpaceDashboardStats() {
    this.spaceStats = new SpaceDashboardInfo();
    return this.spaceApiService.getSpaceDashboardStats().pipe(
      map((response: SpaceDashboardInfo) => {
        this.spaceStats = response;
      })
    );
  }

  public getDrawingDashboardStats() {
    this.drawingStats = new DrawingDashboardInfo();
    return this.floorPlanApiService.getDrawingDashboardCounts().pipe(
      map((response: DrawingDashboardInfo) => {
        this.drawingStats = response;
      })
    );
  }

  public getInvitationDashboardStats() {
    return this.invitationApiService.getInvitationDashboardStats().pipe(
      map((response: InvitationDashboardInfo) => {
        this.invitationStats = response;
      })
    );
  }

  public getClassificationRequestDashboardStats() {
    return this.classificationApiService.getClassificationRequestDashboardStats().pipe(
      map((response: ClassificationRequestDashboardInfo) => {
        this.classificationRequestStats = response;
      })
    );
  }

  public getWorkOrderDashboardStats(): Observable<WorkOrderDashboardInfo> {
    this.workOrderStats = new WorkOrderDashboardInfo();
    return this.workOrdersApiService.getWorkOrderDashboardStats().pipe(
      map((response: WorkOrderDashboardInfo) => {
        this.workOrderStats = response;
        return response;
      })
    );
  }

  public getSectionDashboardStats() {
    this.sectionStats = new SectionDashboardInfo();
    return this.sectionApiService.getSectionDashboardStats().pipe(
      map((response: SectionDashboardInfo) => {
        this.sectionStats = response;
      })
    );
  }

  public getProjectDashboardStats() {
    this.projectStats = new ProjectDashboardInfo();
    return this.projectApiService.getProjectDashboardStats().pipe(
      map((response: ProjectDashboardInfo) => {
        this.projectStats = response;
      })
    );
  }

  public getRequirementDashboardStats() {
    this.requirementStats = new RequirementDashboardInfo();
    return this.requirementsApiService.getRequirementDashboardStats().pipe(
      map((response: RequirementDashboardInfo) => {
        this.requirementStats = response;
      })
    );
  }

  public getMedicalEquipmentWorkOrderDashboardStats(): Observable<MedicalEquipmentWorkOrderDashboardInfo> {
    this.medicalEquipmentWorkOrderStats = new MedicalEquipmentWorkOrderDashboardInfo();
    return this.medicalEquipmentWorkOrdersApiService.getMedicalEquipmentWorkOrderDashboardStats().pipe(
      map((response: MedicalEquipmentWorkOrderDashboardInfo) => {
        this.medicalEquipmentWorkOrderStats = response;
        return response;
      })
    );
  }

  public getAssemblageDashboardStats() {
    this.assemblageManagementStats = new AssemblageManagementStats();
    return this.assemblageApiService.getAssemblageDashboardStats().pipe(
      map((response: AssemblageManagementStats) => {
        this.assemblageManagementStats = response;
      })
    );
  }
}
