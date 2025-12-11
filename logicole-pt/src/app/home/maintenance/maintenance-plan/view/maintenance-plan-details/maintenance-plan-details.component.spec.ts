import {MaintenancePlanDetailsComponent} from './maintenance-plan-details.component';
import {MaintenancePlanTestModule} from '../../test/maintenance-plan-test.module';
import {TestBed} from '@angular/core/testing';
import {By} from '@angular/platform-browser';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {DebugElement} from '@angular/core';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {AssetRef} from '@lc-asset-management-models';
import {Nomenclature, NomenclatureRef, SpecialtyRef} from '@lc-asset-classification-models';
import {OrganizationRef, UserProfile} from '@lc-app-models';
import {UserProfileRef} from '../../../../../models/user-profile-ref.model';
import {ItemRef} from '@lc-abi-models';
import {of} from 'rxjs';
import {Transition} from '@uirouter/core';
import {Metadata} from '../../../../../models/metadata.model';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {MaintenancePlanIntervalsComponent} from '../../component/maintenance-plan-intervals/maintenance-plan-intervals.component';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {NomenclatureClassNameRef} from '../../../../asset/classification/nomenclature/models/nomenclature-class-name-ref.model';
import {ProfileService} from '@lc-services/*';
import {RouteMedicalEquipmentConstants} from '../../../../asset/medical-equipment/constants/route-medical-equipment.constants';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';
import Spy = jasmine.Spy;

class MaintenancePlanDetailsPageObject extends BasePageObject<MaintenancePlanDetailsComponent> {

  public readonly NOMENCLATURE: string = 'nomenclature';
  public readonly PRODUCT: string = 'product';
  public readonly DEVICE_CODE: string = 'deviceCode';
  public readonly RISK_LEVEL: string = 'riskLevel';
  public readonly LIFE_EXPECTANCY: string = 'lifeExpectancy';
  public readonly ECN: string = 'ecn';
  public readonly CREATED_DATE: string = 'createdDate';
  public readonly CREATED_BY: string = 'createdBy';
  public readonly MAINTENANCE_RESPONSIBILITY: string = 'maintenanceResponsibility';
  public readonly PROCEDURE: string = 'procedure';
  public readonly PROCEDURE_NUMBER: string = 'procedureNumber';
  public readonly LOCAL_PROCEDURE: string = 'localProcedure';
  public readonly REVISED_BY: string = 'revisedBy';
  public readonly REVISED_DATE: string = 'revisedDate';
  public readonly DEVICE_CLASS_NAME: string = 'deviceClassName';
  public readonly DEVICE_CLASS_CODE: string = 'deviceClassCode';
  public readonly MANAGED_BY: string = 'managedBy';

  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }

  public getSpecialtyLabel(): DebugElement {
    return this.fixture.debugElement.query(By.css('#specialty dt'));
  }

  public getSpecialtyValue(index: number): DebugElement {
    return this.fixture.debugElement.queryAll(By.css('#specialty dd'))[index];
  }

  public getBackButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#backButton'));
  }

  public getEditPlanButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#editPlanButton');
  }

  public getSavePlanButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#savePlanButton');
  }

  public getCancelEditPlanButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#cancelEditPlanButton');
  }

  public getMaintenancePlanIntervals(): MaintenancePlanIntervalsComponent {
    return this.fixture.debugElement.query(By.css('lc-maintenance-plan-intervals'))
      .injector.get(MaintenancePlanIntervalsComponent);
  }

  public getCloneButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#cloneButton'));
  }
}

describe('MaintenancePlanDetailsComponent', () => {
  let test: ComponentTestUtility<MaintenancePlanDetailsComponent>;
  let pageObject: MaintenancePlanDetailsPageObject;
  let maintenancePlanApiService: MaintenancePlanApiService;
  let updateMaintenancePlanDetail: Spy;
  let datePipe: DmlesDatePipe;
  let maintenancePlan: MaintenancePlan;
  let nomenclature: Nomenclature;
  let nomenclatureClassNameRef: NomenclatureClassNameRef;
  let profileService: ProfileService;

  function createNomenclature(): Nomenclature {
    const nomenclature: Nomenclature = new Nomenclature();
    nomenclature.id = 'testId';
    nomenclature.nomenclatureCode = 'testCode';
    nomenclature.nomenclatureText = 'testText';
    nomenclature.riskLevel = 'testRisk';
    nomenclature.lifeExpectancyYearsQty = 2;
    nomenclature.specialtyRefs = [createSpecialtyRef()];

    nomenclatureClassNameRef = new NomenclatureClassNameRef();
    nomenclatureClassNameRef.code = 'testCode';
    nomenclatureClassNameRef.text = 'testText';
    nomenclature.nomenclatureClassNameRef = nomenclatureClassNameRef;

    return nomenclature;
  }

  function createSpecialtyRef(): SpecialtyRef {
    const specialtyRef: SpecialtyRef = new SpecialtyRef();
    specialtyRef.name = 'testSpecialty';
    return specialtyRef;
  }

  function createMaintenancePlanStub(nomenclature: Nomenclature): MaintenancePlan {
    const maintenancePlan = new MaintenancePlan();
    maintenancePlan.id = 'testId';
    maintenancePlan.maintenanceResponsibility = 'Other';
    maintenancePlan.procedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
    maintenancePlan.localProcedureSummary = new MedicalEquipmentMaintenanceProcedureSummary();
    maintenancePlan.assetRef = new AssetRef();
    maintenancePlan.assetRef.identifier = 'testEcn';
    maintenancePlan.nomenclatureRef = new NomenclatureRef(nomenclature);
    maintenancePlan.managedByNodeRef = new OrganizationRef();
    maintenancePlan.itemRef = new ItemRef();
    maintenancePlan.itemRef.commonModel = 'testCommonModel';
    maintenancePlan.createdByUserProfileRef = new UserProfileRef();
    maintenancePlan.createdByUserProfileRef.fullName = 'Test User';
    maintenancePlan.revisedByUserProfileRef = new UserProfileRef();
    maintenancePlan.revisedByUserProfileRef.fullName = 'Test User';
    maintenancePlan._metadata = new Metadata();
    maintenancePlan._metadata.createdDate = new Date();
    maintenancePlan._metadata.modifiedDate = new Date();
    return maintenancePlan;
  }

  describeComponentTests(MaintenancePlanDetailsComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenancePlanDetailsPageObject();
    maintenancePlanApiService = TestBed.inject(MaintenancePlanApiService);
    datePipe = TestBed.inject(DmlesDatePipe);
    profileService = TestBed.inject(ProfileService);

    nomenclature = createNomenclature();
    maintenancePlan = createMaintenancePlanStub(nomenclature);

    const transition: Transition = TestBed.inject(Transition);
    spyOn(transition, 'params').and.returnValue({'id': maintenancePlan.id});
    spyOn(maintenancePlanApiService, 'findById').withArgs(maintenancePlan.id).and.returnValue(of(maintenancePlan));
    spyOn(maintenancePlanApiService, 'getNomenclatureById').withArgs(nomenclature.id).and.returnValue(of(nomenclature));
    updateMaintenancePlanDetail = spyOn(maintenancePlanApiService, 'updateMaintenancePlanDetail');
    updateMaintenancePlanDetail.and.callThrough();

    test.checkElements.and.returnValue(true);

    profileService.selectedProfile = new UserProfile();
    profileService.selectedProfile.currentNodeRef = new OrganizationRef();
    profileService.selectedProfile.currentNodeRef.ancestry = 'testAncestry';
  });

  it('Should have card title \'Maintenance Plan Details\'', () => {
    test.initializeComponent();
    expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
  });

  it('Should navigate back When clicking Back button', () => {
    test.initializeComponent();
    pageObject.getBackButton().nativeElement.click();
    expect(test.navigateBack).toHaveBeenCalled();
  });

  it('Should navigate to Nomenclature details when Nomenclature link clicked', () => {
    test.initializeComponent();
    pageObject.getLcReadonlyLabelValue(pageObject.NOMENCLATURE).onValueClicked();
    expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS, {id: maintenancePlan.nomenclatureRef.id});
  });

  it('Should navigate to Product details when Product link clicked', () => {
    test.initializeComponent();
    pageObject.getLcReadonlyLabelValue(pageObject.PRODUCT).onValueClicked();
    expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.ITEM_DETAILS, {id: maintenancePlan.itemRef.id});
  });

  it('Should navigate to ECN details when ECN link clicked', () => {
    test.initializeComponent();
    pageObject.getLcReadonlyLabelValue(pageObject.ECN).onValueClicked();
    expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, {id: maintenancePlan.assetRef.id});
  });

  describe('Edit Plan Button', () => {
    it('Should exist when allowed to edit maintenance plan', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT).and.returnValue(true);
      test.initializeComponent();
      expect(pageObject.getEditPlanButton()).toBeTruthy();
    });

    it('Should not exist when not allowed to edit maintenance plan', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT).and.returnValue(false);
      test.initializeComponent();
      expect(pageObject.getEditPlanButton()).toBeFalsy();
    });

    it('Should not be available when the maintenance plan managed by org is different from the current user', () => {
      maintenancePlan.managedByNodeRef = {id: 'otherOrg'} as OrganizationRef;
      profileService.selectedAccess = {id: 'org'} as OrganizationRef;
      test.initializeComponent();
      expect(pageObject.getEditPlanButton()).toBeFalsy();
    });

    it('Should enable edit mode when clicked', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT).and.returnValue(true);
      test.initializeComponent();
      pageObject.getEditPlanButton().click();
      expect(test.component.isInEdit).toBeTruthy();
    });

    it('Should not exist when in edit mode', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT).and.returnValue(true);
      test.component.onEditPlan(maintenancePlan);
      test.initializeComponent();
      expect(pageObject.getEditPlanButton()).toBeFalsy();
    });
  });

  describe('Save Plan Button', () => {
    beforeEach(() => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT).and.returnValue(true);
      test.component.onEditPlan(maintenancePlan);
      test.initializeComponent();
    });

    it('Should not exist when not in edit mode', () => {
      test.component.isInEdit = false;
      test.detectChanges();
      expect(pageObject.getSavePlanButton()).toBeFalsy();
    });

    it('Should exist when in edit mode', () => {
      expect(pageObject.getSavePlanButton()).toBeTruthy();
    });

    it('Should save when valid form submitted', () => {
      spyOnProperty(test.component.maintenancePlanForm, 'valid').and.returnValue(true);
      pageObject.getSavePlanButton().click();
      expect(updateMaintenancePlanDetail).toHaveBeenCalledWith(test.component.editMaintenancePlan);
    });

    it('Should not save when invalid form submitted', () => {
      spyOnProperty(test.component.maintenancePlanForm, 'valid').and.returnValue(false);
      pageObject.getSavePlanButton().click(maintenancePlan);
      expect(updateMaintenancePlanDetail).toHaveBeenCalledTimes(0);
    });

    it('Should return to view mode after successful save', () => {
      spyOnProperty(test.component.maintenancePlanForm, 'valid').and.returnValue(true);
      pageObject.getSavePlanButton().click();
      expect(test.component.isInEdit).toBeFalsy();
    });
  });

  describe('Cancel Edit Plan Button', () => {
    beforeEach(() => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_EDIT).and.returnValue(true);
      test.component.onEditPlan(maintenancePlan);
      test.initializeComponent();
    });

    it('Should not exist when not in edit mode', () => {
      test.component.isInEdit = false;
      test.detectChanges();
      expect(pageObject.getCancelEditPlanButton()).toBeFalsy();
    });

    it('Should exist when in edit mode', () => {
      expect(pageObject.getCancelEditPlanButton()).toBeTruthy();
    });

    it('Should return to view mode when clicked', () => {
      pageObject.getCancelEditPlanButton().click();
      expect(test.component.isInEdit).toBeFalsy();
    });
  });

  describe('Maintenance Plan View', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should display the Nomenclature', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.NOMENCLATURE).label).toEqual('Nomenclature');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.NOMENCLATURE).value).toEqual(maintenancePlan.nomenclatureRef.nomenclatureText);
    });

    it('Should display the Product', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PRODUCT).label).toEqual('Product');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PRODUCT).value).toEqual(maintenancePlan.itemRef.commonModel);
    });

    it('Should display the ECN', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.ECN).label).toEqual('ECN');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.ECN).value).toEqual(maintenancePlan.assetRef.identifier);
    });

    it('Should display the Maintenance Responsibility', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.MAINTENANCE_RESPONSIBILITY).label).toEqual('Maintenance Responsibility');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.MAINTENANCE_RESPONSIBILITY).value).toEqual(maintenancePlan.maintenanceResponsibility);
    });

    it('Should display the Device Code', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DEVICE_CODE).label).toEqual('Device Code');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DEVICE_CODE).value).toEqual(nomenclature.nomenclatureCode);
    });

    it('Should display the Specialty', () => {
      expect(pageObject.getSpecialtyLabel().nativeElement.textContent.trim()).toEqual('Specialty');
      expect(pageObject.getSpecialtyValue(0).nativeElement.textContent.trim()).toEqual(nomenclature.specialtyRefs[0].name);
    });

    it('Should display the Device Class Name', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DEVICE_CLASS_NAME).label).toEqual('Device Class Name');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DEVICE_CLASS_NAME).value).toEqual(nomenclatureClassNameRef.text);
    });

    it('Should display the Device Class Code', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DEVICE_CLASS_CODE).label).toEqual('Device Class Code');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.DEVICE_CLASS_CODE).value).toEqual(nomenclatureClassNameRef.code);
    });

    it('Should display the Risk Level', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.RISK_LEVEL).label).toEqual('Risk Level');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.RISK_LEVEL).value).toEqual('' + nomenclature.riskLevel);
    });

    it('Should display the Life Expectancy', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.LIFE_EXPECTANCY).label).toEqual('Life Expectancy');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.LIFE_EXPECTANCY).value).toEqual('' + nomenclature.lifeExpectancyYearsQty);
    });

    it('Should display the Created By', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.CREATED_BY).label).toEqual('Created By');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.CREATED_BY).value).toEqual(maintenancePlan.createdByUserProfileRef.fullName);
    });

    it('Should display the Created Date', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.CREATED_DATE).label).toEqual('Created Date');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.CREATED_DATE).value).toEqual(datePipe.transform(maintenancePlan._metadata.createdDate));
    });

    it('Should display the Procedure', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PROCEDURE_NUMBER).label).toEqual('Procedure');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.PROCEDURE_NUMBER).value).toEqual(maintenancePlan.procedureSummary.procedureTitle + ' - ' + maintenancePlan.procedureSummary.versionNumber);
    });

    it('Should display the Revised By', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.REVISED_BY).label).toEqual('Revised By');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.REVISED_BY).value).toEqual(maintenancePlan.revisedByUserProfileRef.fullName);
    });

    it('Should display the Revised Date', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.REVISED_DATE).label).toEqual('Revised Date');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.REVISED_DATE).value).toEqual(datePipe.transform(maintenancePlan._metadata.modifiedDate));
    });

    it('Should display the Managed By', () => {
      expect(pageObject.getLcReadonlyLabelValue(pageObject.MANAGED_BY).label).toEqual('Managed By');
      expect(pageObject.getLcReadonlyLabelValue(pageObject.MANAGED_BY).value).toEqual(maintenancePlan.managedByNodeRef.name);
    });
  });

  describe('Maintenance Plan Edit', () => {
    beforeEach(() => {
      test.initializeComponent();
      test.component.onEditPlan(maintenancePlan);
      test.detectChanges();
    });

    describe('Maintenance Responsibility', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcDropdown(pageObject.MAINTENANCE_RESPONSIBILITY).isReadOnly).toBe(false);
      });

      it('Should be required', () => {
        expect(pageObject.getLcDropdown(pageObject.MAINTENANCE_RESPONSIBILITY).isRequired).toBe(true);
      });

      it('Should be populated with values from API When edit is triggered', () => {
        expect(test.component.maintenanceResponsibilities.length).toBeGreaterThan(0);
      });
    });

    describe('Procedure', () => {
      it('Should be editable', () => {
        expect(pageObject.getLcDropdown(pageObject.PROCEDURE).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcDropdown(pageObject.PROCEDURE).isRequired).toBeFalsy();
      });
    });

    describe('Local Procedure', () => {
      beforeEach(() => {
        test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE).and.returnValue(true);
        test.reloadComponent();
      });

      it('Should be editable', () => {
        expect(pageObject.getLcDropdown(pageObject.LOCAL_PROCEDURE).isReadOnly).toBeFalsy();
      });

      it('Should not be required', () => {
        expect(pageObject.getLcDropdown(pageObject.LOCAL_PROCEDURE).isRequired).toBeFalsy();
      });
    });

    it('Should update maintenance intervals to be in edit', () => {
      expect(pageObject.getMaintenancePlanIntervals().isInEdit).toBe(true);
    });
  });

  describe('Maintenance Intervals', () => {
    beforeEach(() => {
      test.component.isInEdit = false;
      test.initializeComponent();
    });

    it('Should be set to the maintenance plan', (done) => {
      test.component.maintenancePlan$.subscribe((maintenancePlan) => {
        expect(pageObject.getMaintenancePlanIntervals().maintenancePlan).toBe(maintenancePlan);
        done();
      });
    });

    it('Should show maintenance intervals in read only', () => {
      expect(pageObject.getMaintenancePlanIntervals().isInEdit).toBe(false);
    });
  });

  it('Should display the Clone button when allowed access', () => {
    test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CLONE).and.returnValue(true);
    test.initializeComponent();
    expect(pageObject.getCloneButton()).toBeTruthy();
  });

  it('Should not display the Clone button when not allowed access', () => {
    test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CLONE).and.returnValue(false);
    test.initializeComponent();
    expect(pageObject.getCloneButton()).toBeFalsy();
  });

  it('Should route user to the New Maintenance Plan page', () => {
    test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CLONE).and.returnValue(true);
    test.initializeComponent();
    pageObject.getCloneButton().nativeElement.click();
    expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.NEW_MAINTENANCE_PLAN, {id: maintenancePlan.id});
  });
});
