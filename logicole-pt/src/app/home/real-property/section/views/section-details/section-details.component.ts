import {Component, Input, OnDestroy, OnInit, Renderer2, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcMessageBoxComponent} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ReplaySubject} from 'rxjs';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {Section} from '../../models/section.model';
import {SectionHeader} from '../../models/section-header.model';
import {LocationHierarchy, RealPropertyBase} from '../../../common/real-property.base';
import {finalize, takeUntil} from 'rxjs/operators';
import {SectionCoreTabPaneComponent} from '../../components/section-core-tab-pane/section-core-tab-pane.component';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {Floor} from '../../../space/models/floor.model';
import {FloorRef} from '../../../space/models/floor-ref.model';
import {Facility} from '../../../models/facility.model';
import {FacilityRef} from '../../../models/facility-ref.model';
import {FormBuilder, FormControl, FormGroup} from '@angular/forms';
import {SectionApiService} from '../../../services/section-api.service';
import {SectionService} from '../../../services/section.service';
import {Transition} from '@uirouter/core';
import {SectionAssetsTabPaneComponent} from '../../components/section-assets-tab-pane/section-assets-tab-pane.component';
import {SectionAttachmentsComponent} from '../../components/section-attachments/section-attachments.component';
import {SectionRelatedRecordsTabPaneComponent} from '../../components/section-related-records-tab-pane/section-related-records-tab-pane.component';
import {WindowService} from '../../../../../services/window.service';
import {TextValue} from '../../../../../models/text-value.model';

@Component({
  selector: 'lc-section-details',
  templateUrl: './section-details.component.html',
  styleUrls: ['section-details.component.scss']
})
export class SectionDetailsComponent extends RealPropertyBase implements OnInit, OnDestroy {

  @Input() public newSection: boolean = false;

  @ViewChild('sectionCoreTabPane') public sectionCoreTabPane: SectionCoreTabPaneComponent;

  public locationHierarchy$: ReplaySubject<LocationHierarchy> = new ReplaySubject<LocationHierarchy>();
  public locationHierarchies: LocationHierarchy[] = [];
  public isLoadingLocationHierarchies: boolean = false;

  public sectionHeaderEdit: SectionHeader;
  public selectedSectionIds: string[] = [];

  public isLoading: boolean = false;
  public currentPage: number = 1;
  public areFloorsLoading: boolean = false;
  public selectedFacility: Facility = null;
  public sectionHeaderForm: FormGroup;
  public locationHierarchyControl: FormControl;

  public allFloors: Floor[] = [];
  public allFloorTextValues: TextValue[] = [];
  public preSelectedFloorTextValue: TextValue = new TextValue();
  public selectedFloorTextValue: TextValue = new TextValue();

  public checkingSectionName: boolean = false;
  public sectionNameCheckSuccess: string;
  public sectionNameCheckFailure: string;

  public createElement: string = ElementConstants.REAL_PROPERTY_SECTION_CREATE;
  public headerUpdateElement: string = ElementConstants.REAL_PROPERTY_SECTION_HEADER_UPDATE;

  public canDeleteSection: boolean;
  public canEditRecordStatus: boolean = false;
  public canEditHeader: boolean = false;

  @ViewChild('confirmSectionIsActiveBox') public confirmSectionIsActiveBox: LcMessageBoxComponent;
  public confirmSectionIsActiveBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('confirmSectionDeleteBox') public confirmSectionDeleteBox: LcMessageBoxComponent;
  public confirmSectionDeleteBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('sectionAssetsTabPaneComponent') public sectionAssetsTabPaneComponent: SectionAssetsTabPaneComponent;
  @ViewChild('sectionAttachmentsComponent') public sectionAttachmentsComponent: SectionAttachmentsComponent;
  @ViewChild('sectionRelatedRecordsTabPaneComponent') public sectionRelatedRecordsTabPaneComponent: SectionRelatedRecordsTabPaneComponent;
  @ViewChild('sectionCoreTabPaneComponent') public sectionCoreTabPaneComponent: SectionCoreTabPaneComponent;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private sectionApiService: SectionApiService,
              public sectionService: SectionService,
              public locationHierarchyService: LocationHierarchyService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              public stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private transition: Transition,
              private formBuilder: FormBuilder,
              private renderer: Renderer2,
              private windowService: WindowService) {
    super();
  }

  public ngOnInit() {
    if (this.transition.params()) {
      let idParam = this.transition.params().id;
      if (idParam === 'multi') {
        this.selectedSectionIds = this.sectionService.pagedSectionIds;
        idParam = this.selectedSectionIds[0];
      }
      this.loadData(idParam);
    }

    this.canDeleteSection = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_DELETE);
    this.canEditRecordStatus = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_STATUS_EDIT);
    this.canEditHeader = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_HEADER_UPDATE);

    this.sectionService.editingHeader = false;
    this.sectionService.editingAnyComponent = false;
    this.sectionService.editingCustomFields = false;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData(id: string) {
    if (this.newSection) {
      this.sectionHeaderEdit = new SectionHeader();
      // default active to true
      this.sectionHeaderEdit.isRecordActive = true;

      if (this.sectionService.addingNewSectionLikeSelectedSection) {
        if (this.sectionService.selectedSection.facilityRef) {
          this.loadFloors(this.sectionService.selectedSection.facilityRef.id);
          this.getLocationHierarchies();
        }
      }
    } else {
      this.loadSection(id);
    }

    this.locationHierarchyControl = new FormControl('');
    this.sectionHeaderForm = this.createForm();
    this.windowService.scrollToTop();
  }

  private loadSection(id: string): void {
    this.sectionApiService.getSectionById(id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((section) => {
        this.sectionService.setSelectedSection(section);
        this.sectionHeaderEdit = this.utilService.deepCopy(this.sectionService.selectedSection);

        if (this.sectionAssetsTabPaneComponent) {
          this.sectionAssetsTabPaneComponent.refreshAssetsPanel();
        }

        if (this.sectionRelatedRecordsTabPaneComponent) {
          this.sectionRelatedRecordsTabPaneComponent.refreshRelatedRecords();
        }

        if (this.sectionAttachmentsComponent) {
          this.sectionAttachmentsComponent.refreshAttachments();
        }

        if (this.sectionCoreTabPaneComponent) {
          this.sectionCoreTabPaneComponent.refreshCoreTabPane();
        }

        this.getLocationHierarchies();
      }, error => {
        this.processLoadError(error);
      });
  }

  private getLocationHierarchies(): void {
    if (this.sectionService.selectedSection.facilityRef) {
      this.isLoadingLocationHierarchies = true;
      this.locationHierarchyService.loadLocationHierarchy(this.sectionService.selectedSection.facilityRef.id)
        .pipe(
          finalize(() => {
            this.isLoadingLocationHierarchies = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(locationHierarchy => {
          this.locationHierarchies = [locationHierarchy];
          this.locationHierarchy$.next(locationHierarchy);

          if (this.sectionService.addingNewSectionLikeSelectedSection) {
            this.goToSectionHeaderEdit();
          }
        });
      this.loadFloors(this.sectionService.selectedSection.facilityRef.id);
    }
  }

  public cancelSectionHeaderEdit(): void {
    this.sectionService.editingHeader = false;
    this.sectionService.editingAnyComponent = false;
  }

  public confirmSectionInactive(action: string): void {
    if (this.canEditRecordStatus && action === 'Yes') {
      if (this.sectionService.selectedSection.isRecordActive) {
        this.sectionService.setSectionActive(this.sectionService.selectedSection.id, false).pipe(takeUntil(this.destroy$)).subscribe(section => {
          this.sectionHeaderEdit.isRecordActive = section.isRecordActive;
          this.sectionService.selectedSection.isRecordActive = section.isRecordActive;
          this.sectionService.refreshSectionManagementDataRequired$.next(true);
          this.notificationService.successMsg('Record has been set to Inactive');
        }, () => {
          this.sectionHeaderEdit.isRecordActive = this.sectionService.selectedSection.isRecordActive;
        });
      } else {
        this.sectionService.setSectionActive(this.sectionService.selectedSection.id, true).pipe(takeUntil(this.destroy$)).subscribe(section => {
          this.sectionHeaderEdit.isRecordActive = section.isRecordActive;
          this.sectionService.selectedSection.isRecordActive = section.isRecordActive;
          this.sectionService.refreshSectionManagementDataRequired$.next(true);
          this.notificationService.successMsg('Record has been set to Active');
        }, () => {
          this.sectionHeaderEdit.isRecordActive = this.sectionService.selectedSection.isRecordActive;
        });
      }
    } else {
      this.sectionHeaderEdit.isRecordActive = this.sectionService.selectedSection.isRecordActive;
    }

  }

  public getSectionHeaderEdit() {
    return this.sectionHeaderEdit;
  }

  public goBack(): void {
    this.sectionService.editingAnyComponent = false;
    this.navigationService.back();
  }

  public goToSectionHeaderEdit(): void {
    this.sectionHeaderEdit = new SectionHeader(this.sectionService.selectedSection);
    if (this.sectionService.addingNewSectionLikeSelectedSection) {
      // if this component is being displayed on the New Section view when doing a "clone"
      this.sectionHeaderEdit.sectionName = '';
    }
    this.selectedFacility = this.locationHierarchies[0].facility;
    this.areFloorsLoading = true;
    this.allFloorTextValues = [];
    const floorsInitSubscription = this.sectionApiService.getFloorsByFacilityId(this.selectedFacility.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((floors) => {
        this.allFloors = floors.map(floor => new Floor(floor));
        this.allFloorTextValues = this.utilService.sortByName(floors.map(floor => this.getTextValueForFloor(floor)), 'value');
        const selectedFloor: Floor = new Floor();
        selectedFloor.id = this.sectionHeaderEdit.floorRef.id;
        selectedFloor.name = this.sectionHeaderEdit.floorRef.name;
        selectedFloor.identifier = this.sectionHeaderEdit.floorRef.identifier;
        this.preSelectedFloorTextValue = this.getTextValueForFloor(selectedFloor);
        this.selectedFloorTextValue = this.getTextValueForFloor(selectedFloor);
      });
    floorsInitSubscription.add(() => this.areFloorsLoading = false);

    const locationHierarchy = this.locationHierarchies[0];
    this.sectionHeaderForm.setValue({
      locationHierarchy: {
        installation: {
          name: locationHierarchy.installation.name,
          installation: locationHierarchy.installation,
        },
        site: {
          name: `${locationHierarchy.site.rpsuid} - ${locationHierarchy.site.name}`,
          site: locationHierarchy.site,
        },
        facility: {
          name: `${this.sectionService.selectedSection.facilityRef.facilityNumber} - ${this.sectionService.selectedSection.facilityRef.name}`,
          facilityRef: this.sectionService.selectedSection.facilityRef,
        },
      },
    });

    this.sectionService.editingHeader = true;
    if (!this.sectionService.addingNewSectionLikeSelectedSection) {
      this.sectionService.editingAnyComponent = true;
    }
  }

  private getTextValueForFloor(floor: Floor): TextValue {
    const text = floor.name || floor.identifier || '';
    const value = floor.id;
    return new TextValue({text: text, value: value});
  }

  private loadFloors(facilityId: string): void {
    this.areFloorsLoading = true;
    this.allFloorTextValues = [];
    const floorsSubscription = this.sectionApiService.getFloorsByFacilityId(facilityId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((floors) => {
        this.allFloors = floors.map(floor => new Floor(floor));
        this.allFloorTextValues = this.utilService.sortByName(this.allFloors.map(floor => this.getTextValueForFloor(floor)), 'value');
        this.preSelectedFloorTextValue = new TextValue();
        this.selectedFloorTextValue = new TextValue();
      });
    floorsSubscription.add(() => this.areFloorsLoading = false);
  }

  private createForm(): FormGroup {
    return this.formBuilder.group({
      locationHierarchy: this.locationHierarchyControl,
    });
  }

  public isValid(): boolean {
    let valid: boolean = false;
    if (this.isFormValid()) {
      valid = true;
      if (this.utilService.isNullOrEmpty(this.sectionHeaderEdit.sectionName)) {
        this.notificationService.errorMsg('Please enter a Section Name');
        valid = false;
      }
    }
    return valid;
  }

  public isFormValid() {
    const installationRefContainerList = this.sectionHeaderForm.get('locationHierarchy').value.installation;
    const siteRefContainerList = this.sectionHeaderForm.get('locationHierarchy').value.site;
    const facilityRefContainerList = this.sectionHeaderForm.get('locationHierarchy').value.facility;

    if (installationRefContainerList && installationRefContainerList.length === 0) {
      this.locationHierarchyService.notificationService.errorMsgWithHtml(this.locationHierarchyService.utilService.getFormGroupValidationError(this.sectionHeaderForm));
      return false;
    } else if (!this.sectionHeaderForm.valid && this.utilService.isNullOrEmpty(installationRefContainerList)) {
      this.locationHierarchyService.notificationService.errorMsgWithHtml(this.locationHierarchyService.utilService.getFormGroupValidationError(this.sectionHeaderForm));
      return false;
    } else if (siteRefContainerList && siteRefContainerList.length === 0) {
      this.locationHierarchyService.notificationService.errorMsgWithHtml(this.locationHierarchyService.utilService.getFormGroupValidationError(this.sectionHeaderForm));
      return false;
    } else if (!this.sectionHeaderForm.valid && this.utilService.isNullOrEmpty(siteRefContainerList)) {
      this.locationHierarchyService.notificationService.errorMsgWithHtml(this.locationHierarchyService.utilService.getFormGroupValidationError(this.sectionHeaderForm));
      return false;
    } else if (facilityRefContainerList && facilityRefContainerList.length === 0) {
      this.locationHierarchyService.notificationService.errorMsgWithHtml(this.locationHierarchyService.utilService.getFormGroupValidationError(this.sectionHeaderForm));
      return false;
    } else if (!this.sectionHeaderForm.valid && this.utilService.isNullOrEmpty(facilityRefContainerList)) {
      this.locationHierarchyService.notificationService.errorMsgWithHtml(this.locationHierarchyService.utilService.getFormGroupValidationError(this.sectionHeaderForm));
      return false;
    } else {
      return true;
    }
  }

  public save(): void {
    if (this.isValid()) {
      if (this.sectionHeaderEdit.sectionName === this.sectionService.selectedSection.sectionName) {
        this.checkingSectionName = false;
        this.updateSectionHeader();
      } else {
        this.sectionService.isSectionNameUnique(
          this.sectionHeaderEdit.facilityRef.id,
          this.sectionHeaderEdit.sectionId,
          this.sectionHeaderEdit.sectionName,
          this.sectionService.selectedSection.systemRef.id,
          this.sectionService.selectedSection.subsystemRef.id,
          this.sectionService.selectedSection.assemblyCategoryRef.id,
          this.sectionService.selectedSection.componentSubtypeRef.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(isSectionNameUnique => {
            if (isSectionNameUnique) {
              this.updateSectionHeader();
            } else {
              this.notificationService.errorMsg('The Section Name is not unique');
            }
          });
      }
    }
  }

  private updateSectionHeader() {
    this.sectionApiService.updateSectionHeader(this.sectionHeaderEdit).pipe(takeUntil(this.destroy$)).subscribe(section => {
      this.sectionService.setSelectedSection(section);
      this.locationHierarchies = [];
      this.getLocationHierarchies();

      this.notificationService.successMsg('Section Header has been updated');
      this.sectionService.editingHeader = false;
      this.sectionService.editingAnyComponent = false;

      // refresh Section Summaries list
      this.sectionService.refreshSectionManagementDataRequired$.next(true);
    });
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public switchTab(paneName: string) {
    setTimeout(() => {
      this.renderer.selectRootElement('#' + paneName, true).focus();
      this.windowService.scrollToTop();
    }, 100);
  }

  public showConfirmSectionActiveBox(): void {
    if (this.canEditRecordStatus) {
      this.confirmSectionIsActiveBox.showDialog();
    }
  }

  public currentSectionChanged(index: number): void {
    this.sectionService.addingNewSectionLikeSelectedSection = false;
    this.loadSection(this.selectedSectionIds[index]);
  }

  public isPaginationVisible(): boolean {
    return this.sectionService.pagedSectionIds.length > 1
      && !this.newSection
      && !this.sectionService.isAnySectionCardBeingEdited();
  }

  public goToNewSectionLikeCurrentSectionView(): void {
    this.sectionService.selectedSection.sectionConditionIndex = 0;
    this.sectionService.addingNewSectionLikeSelectedSection = true;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SECTION);
  }

  public goToNewSectionView(): void {
    this.sectionService.selectedSection = new Section();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SECTION);
  }

  public confirmationDeleteSection(): void {
    if (this.sectionService.selectedSection.assetRefList !== null && this.sectionService.selectedSection.assetRefList.length > 0) {
      this.notificationService.errorMsg(`The section ${this.sectionService.selectedSection.sectionName} is referenced in Assets. Disassociate all Assets before deleting the section`);
    } else {
      this.confirmSectionDeleteBox.showDialog();
    }
  }

  public deleteSection(action: string) {
    if (action === 'Yes') {
      this.sectionService.deleteSection(this.sectionService.selectedSection.id).pipe(takeUntil(this.destroy$)).subscribe(_ => {
        this.notificationService.successMsg('Section ' + this.sectionService.selectedSection.sectionName + ' has been deleted');
        this.sectionService.refreshSectionManagementDataRequired$.next(true);
        this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
      });
    }
  }

  public floorChanged(textValue: TextValue): void {
    if (this.utilService.isNullOrEmpty(textValue)) {
      this.sectionHeaderEdit.floorRef = null;
    } else {
      this.sectionHeaderEdit.floorRef = this.buildFloorRef(this.selectedFloorTextValue);
    }
  }

  public buildFloorRef(textValue: TextValue): FloorRef {
    const floor = this.allFloors.find(floor => floor.id === textValue.value);
    const floorRef: FloorRef = new FloorRef();
    if (floor != null) {
      floorRef.id = floor.id
      floorRef.name = floor.name;
      floorRef.identifier = floor.identifier;
    }
    return floorRef;
  }

  public onFacilityChange(): void {
    const facilityRefContainerList = this.sectionHeaderForm.get('locationHierarchy').value.facility;
    if (!this.utilService.isNullOrEmpty(facilityRefContainerList)) {
      this.sectionHeaderEdit.facilityRef = new FacilityRef(facilityRefContainerList.facilityRef);
      this.loadFloors(this.sectionHeaderEdit.facilityRef.id);
    }
    this.sectionHeaderEdit.floorRef = this.buildFloorRef(new TextValue());
  }

  public checkSectionName(): void {
    this.checkingSectionName = true;
    this.sectionNameCheckSuccess = null;
    this.sectionNameCheckFailure = null;
    if (this.sectionHeaderEdit.sectionName === this.sectionService.selectedSection.sectionName) {
      this.checkingSectionName = false;
    } else {
      this.sectionService.isSectionNameUnique(
        this.sectionHeaderEdit.facilityRef.id,
        this.sectionHeaderEdit.sectionId,
        this.sectionHeaderEdit.sectionName,
        !this.utilService.isNullOrEmpty(this.sectionService.newSectionSystemRef.id) ?
          this.sectionService.newSectionSystemRef.id : this.sectionService.selectedSection.systemRef.id,
        !this.utilService.isNullOrEmpty(this.sectionService.newSectionSubsystemRef.id) ?
          this.sectionService.newSectionSubsystemRef.id : this.sectionService.selectedSection.subsystemRef.id,
        !this.utilService.isNullOrEmpty(this.sectionService.newSectionAssemblyCategoryRef.id) ?
          this.sectionService.newSectionAssemblyCategoryRef.id : this.sectionService.selectedSection.assemblyCategoryRef.id,
        !this.utilService.isNullOrEmpty(this.sectionService.newSectionComponentSubtypeRef.id) ?
          this.sectionService.newSectionComponentSubtypeRef.id : this.sectionService.selectedSection.componentSubtypeRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(valid => {
          if (valid) {
            this.sectionNameCheckSuccess = 'The Section Name is unique';
          } else {
            this.sectionNameCheckFailure = 'The Section Name is not unique';
          }
          this.checkingSectionName = false;
        }, () => {
          this.notificationService.errorMsg('The Section Name ' + this.sectionHeaderEdit.sectionName + ' could not be checked');
          this.checkingSectionName = false;
        });
    }
  }

  private processLoadError(error: any) {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
  }
}
