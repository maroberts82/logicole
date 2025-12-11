import {TestBed} from '@angular/core/testing';
import {MedicalEquipmentWorkOrderNewComponent} from './medical-equipment-work-order-new.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MedicalEquipmentWorkOrderApiService} from '../../services/medical-equipment-work-order-api.service';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {RouteConstants} from '@lc-constants/*';
import {Transition} from '@uirouter/core';
import {OrganizationRef} from '@lc-app-models';
import {of} from 'rxjs';
import {Asset} from '../../../../asset/asset-management/models/asset.model';
import {MedicalEquipmentWorkOrdersTestModule} from '../../test/medical-equipment-work-orders-test.module';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import Spy = jasmine.Spy;
import anything = jasmine.anything;

class MedicalEquipmentWorkOrderNewComponentPageObject extends BasePageObject<MedicalEquipmentWorkOrderNewComponent> {

  public readonly TYPE: string = 'type';
  public readonly PRIORITY: string = 'priority';
  public readonly WORK_LOCATION: string = 'workLocation';
  public readonly TEMP_LOCATION: string = 'tempLocation';
  public readonly REQUEST_TIME: string = 'requestTime';
  public readonly REQUESTER: string = 'requester';
  public readonly REQUESTER_PHONE_NUMBER: string = 'requesterPhoneNumber';
  public readonly SERVICE_REQUESTED: string = 'serviceRequested';
  public readonly CUSTOMER: string = 'customer';
  public readonly MEDICAL_EQUIPMENT_ASSET = 'medicalEquipmentAsset';


  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }

  public getCancelButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#cancelButton'));
  }

  public getSaveButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#saveButton'));
  }

  public selectCustomer(customerRef: OrganizationRef) {
    this.test.component.workOrder.medicalEquipmentWrapper.customerRef = customerRef;
    this.test.component.onCustomerChange(customerRef);
    this.test.detectChanges();
  }
}

describe('MedicalEquipmentWorkOrderNewComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentWorkOrderNewComponent>;
  let pageObject: MedicalEquipmentWorkOrderNewComponentPageObject;
  let medicalEquipmentWorkOrderApiService: MedicalEquipmentWorkOrderApiService;
  let medicalEquipmentWorkOrderService: MedicalEquipmentWorkOrderService;
  let spyTransitionParams: Spy;

  function createCustomerRef(): OrganizationRef {
    const customerRef = new OrganizationRef();
    customerRef.id = 'testCustomerId';
    customerRef.ancestry = 'ancestry';
    customerRef.name = 'Quaker Oats';
    customerRef.label = 'Eat your oatmeal';
    customerRef.organizationIdentifier = 'QuakerOatsRules';
    return customerRef;
  }

  function createMedicalEquipmentAsset(): Asset {
    const medicalEquipmentAsset = new Asset();
    medicalEquipmentAsset.id = 'testAssetId';
    medicalEquipmentAsset.assetType = 'MEDICAL_EQUIPMENT';
    return medicalEquipmentAsset;
  }

  describeComponentTests(MedicalEquipmentWorkOrderNewComponent, MedicalEquipmentWorkOrdersTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MedicalEquipmentWorkOrderNewComponentPageObject();
    medicalEquipmentWorkOrderApiService = TestBed.inject(MedicalEquipmentWorkOrderApiService);
    medicalEquipmentWorkOrderService = TestBed.inject(MedicalEquipmentWorkOrderService);
    const transition = TestBed.inject(Transition);
    spyTransitionParams = spyOn(transition, 'params');
    spyTransitionParams.and.returnValue({});
    test.checkElements.and.returnValue(true);
  });

  describe('General', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should have card title \'New Work Order\'', () => {
      expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
    });

    it('Should navigate back When clicking Cancel button', () => {
      pageObject.getCancelButton().nativeElement.click();
      expect(test.navigateBack).toHaveBeenCalled();
    });

    it('Should navigate to details page After clicking Save button for valid form', () => {
      spyOnProperty(test.component.newWorkOrderForm, 'invalid').and.returnValue(false);
      pageObject.getSaveButton().nativeElement.click();
      expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS, anything());
    });
  });

  describe('Type', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.TYPE).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.TYPE).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(test.component.workOrderService.unscheduledWorkOrderTypeRefs.length).toEqual(1);
    });
  });

  describe('Priority', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.PRIORITY).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.PRIORITY).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(test.component.workOrderService.priorityGroupRefs.length).toEqual(1);
    });
  });

  describe('Work Location', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.WORK_LOCATION).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.WORK_LOCATION).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(test.component.workOrderService.workLocations.length).toEqual(1);
    });
  });

  describe('Temp Location', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcTextInput(pageObject.TEMP_LOCATION).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcTextInput(pageObject.TEMP_LOCATION).isRequired).toBeFalsy();
    });
  });

  describe('Request Time', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcDatetimeInput(pageObject.REQUEST_TIME).isReadOnly).toBeFalsy();
    });

    it('Should be required', () => {
      expect(pageObject.getLcDatetimeInput(pageObject.REQUEST_TIME).isRequired).toBe(true);
    });

    it('Should have max date populated', () => {
      expect(pageObject.getLcDatetimeInput(pageObject.REQUEST_TIME).maxDate).toBeDefined();
    });
  });

  describe('Requester', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcTextInput(pageObject.REQUESTER).isReadOnly).toBeFalsy();
    });

    it('Should be required', () => {
      expect(pageObject.getLcTextInput(pageObject.REQUESTER).isRequired).toBe(true);
    });
  });

  describe('Requester Phone', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcTextInput(pageObject.REQUESTER_PHONE_NUMBER).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcTextInput(pageObject.REQUESTER_PHONE_NUMBER).isRequired).toBeFalsy();
    });
  });

  describe('Service Requested', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcTextAreaInput(pageObject.SERVICE_REQUESTED).isReadOnly).toBeFalsy();
    });

    it('Should be required', () => {
      expect(pageObject.getLcTextAreaInput(pageObject.SERVICE_REQUESTED).isRequired).toBe(true);
    });
  });

  describe('Customer', () => {
    beforeEach(() => {
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.CUSTOMER).isReadOnly).toBe(false);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(test.component.workOrderService.customerRefs.length).toEqual(1);
    });
  });

  describe('When customer is selected', () => {
    let customerRef: OrganizationRef;

    beforeEach(() => {
      customerRef = createCustomerRef();
    });

    it('Should update the list of available Medical Equipment Assets', () => {
      spyOn(medicalEquipmentWorkOrderService, 'getAvailableAssets').and.returnValue(of([createMedicalEquipmentAsset(), createMedicalEquipmentAsset()]));
      pageObject.selectCustomer(customerRef);
      expect(test.component.availableEquipmentAssets.length).toEqual(2);
    });
  });

  describe('Medical Equipment Asset', () => {
    beforeEach(() => {
      spyOn(medicalEquipmentWorkOrderService, 'getAvailableAssets').and.returnValue(of([createMedicalEquipmentAsset(), createMedicalEquipmentAsset()]));
      test.initializeComponent();
    });

    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.MEDICAL_EQUIPMENT_ASSET).isReadOnly).toBe(false);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(test.component.availableEquipmentAssets.length).toEqual(2);
    });
  });


});
