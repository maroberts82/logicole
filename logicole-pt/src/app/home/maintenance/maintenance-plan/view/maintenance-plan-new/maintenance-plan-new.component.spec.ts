import {fakeAsync, flush, TestBed} from '@angular/core/testing';
import {ItemOption, MaintenancePlanNewComponent} from './maintenance-plan-new.component';
import {MaintenancePlanTestModule} from '../../test/maintenance-plan-test.module';
import {By} from '@angular/platform-browser';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {DebugElement} from '@angular/core';
import {Nomenclature, NomenclatureRef, SpecialtyRef} from '@lc-asset-classification-models';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {of} from 'rxjs';
import {AssetRef} from '@lc-asset-management-models';
import {MaintenancePlanIntervalsComponent} from '../../component/maintenance-plan-intervals/maintenance-plan-intervals.component';
import {Transition} from '@uirouter/core';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {NomenclatureClassNameRef} from 'app/home/asset/classification/nomenclature/models/nomenclature-class-name-ref.model';
import {ItemRef} from '@lc-abi-models';
import {SearchResult} from 'app/models/search-result.model';
import {Asset} from '../../../../asset/asset-management/models/asset.model';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';
import anything = jasmine.anything;
import Spy = jasmine.Spy;

class MaintenancePlanNewPageObject extends BasePageObject<MaintenancePlanNewComponent> {

  public readonly NOMENCLATURE: string = 'nomenclature';
  public readonly ITEM: string = 'item';
  public readonly ECN: string = 'ecn';
  public readonly MAINTENANCE_RESPONSIBILITY: string = 'maintenanceResponsibility';
  public readonly LOCAL_PROCEDURE: string = 'localProcedure';
  public readonly AGENCY_PROCEDURE: string = 'agencyProcedure';

  public getPageTitle(): DebugElement {
    return this.fixture.debugElement.query(By.css('#pageTitle'));
  }

  public getCancelButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#cancelButton'));
  }

  public getSaveButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#saveButton'));
  }

  public getItem(): DebugElement {
    return this.fixture.debugElement.query(By.css('#item'));
  }

  public getEcn(): DebugElement {
    return this.fixture.debugElement.query(By.css('#ecn'));
  }

  public getLocalProcedureNumber(): DebugElement {
    return this.fixture.debugElement.query(By.css(`#${this.LOCAL_PROCEDURE}`));
  }

  public getDeviceCode(): DebugElement {
    return this.fixture.debugElement.query(By.css('#deviceCode dd'));
  }

  public getLifeExpectancy(): DebugElement {
    return this.fixture.debugElement.query(By.css('#lifeExpectancy dd'));
  }

  public getRiskLevel(): DebugElement {
    return this.fixture.debugElement.query(By.css('#riskLevel dd'));
  }

  public getSpecialty(): DebugElement {
    return this.fixture.debugElement.query(By.css('#specialty dd'));
  }

  public getDeviceClassName(): DebugElement {
    return this.fixture.debugElement.query(By.css('#deviceClassName dd'));
  }

  public getDeviceClassCode(): DebugElement {
    return this.fixture.debugElement.query(By.css('#deviceClassCode dd'));
  }

  public selectNomenclature(nomenclature: Nomenclature) {
    this.test.component.selectedNomenclature = nomenclature;
    this.test.component.onNomenclatureSelected(nomenclature);
    this.test.detectChanges();
  }

  public selectProduct(itemOption: ItemOption) {
    this.test.component.selectedItem = itemOption;
    this.test.component.onItemSelected(itemOption);
    this.test.detectChanges();
  }

  public getMaintenancePlanIntervals(): MaintenancePlanIntervalsComponent {
    return this.fixture.debugElement.query(By.css('lc-maintenance-plan-intervals'))
      .injector.get(MaintenancePlanIntervalsComponent);
  }
}

describe('MaintenancePlanNewComponent', () => {
  let test: ComponentTestUtility<MaintenancePlanNewComponent>;
  let pageObject: MaintenancePlanNewPageObject;
  let maintenancePlanApiService: MaintenancePlanApiService;
  let spyTransitionParams: Spy;

  function createNomenclature(): Nomenclature {
    const nomenclature = new Nomenclature();
    nomenclature.id = 'testNom';
    nomenclature.nomenclatureText = 'testText';
    nomenclature.nomenclatureCode = 'testCode';
    nomenclature.riskLevel = 'testRisk';
    nomenclature.lifeExpectancyYearsQty = 2;
    return nomenclature;
  }

  function createSpecialtyRef(): SpecialtyRef {
    const specialtyRef = new SpecialtyRef();
    specialtyRef.name = 'specialtyName';
    return specialtyRef;
  }

  function createItemOption(): ItemOption {
    return new ItemOption({id: '1', deviceCode: 'testCode', enterpriseProductIdentifier: 'epi', commonModel: 'commonModel'} as ItemRef);
  }

  function createAsset(): Asset {
    return new Asset();
  }

  function createItemRef(): ItemRef {
    return new ItemRef();
  }

  describeComponentTests(MaintenancePlanNewComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenancePlanNewPageObject();
    maintenancePlanApiService = TestBed.inject(MaintenancePlanApiService);
    const transition = TestBed.inject(Transition);
    spyTransitionParams = spyOn(transition, 'params');
    spyTransitionParams.and.returnValue({});
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  beforeEach(fakeAsync(() => {
    test.detectChanges();
    flush();
  }));

  describe('General', () => {
    it('Should have card title \'New Maintenance Plan\'', () => {
      expect(pageObject.getPageTitle().nativeElement.textContent).toBe(test.component.pageTitle);
    });

    it('Should navigate back When clicking Cancel button', () => {
      pageObject.getCancelButton().nativeElement.click();
      expect(test.navigateBack).toHaveBeenCalled();
    });

    it('Should navigate to details page After clicking Save button for valid form', () => {
      spyOnProperty(test.component.newMaintenancePlanForm, 'valid').and.returnValue(true);
      pageObject.getSaveButton().nativeElement.click();
      expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_PLAN_DETAILS, anything(), anything());
    });

    it('Should navigate to Maintenance Procedure details After clicking Save button if you came from there', () => {
      const fromLocalProcedureSummary: MedicalEquipmentMaintenanceProcedureSummary = {
        id: 'id',
        procedureIdentifier: 'identifier',
        procedureTitle: 'title',
        versionNumber: 1,
        managedByNodeId: 'test'
      };
      spyTransitionParams.and.returnValue({procedureSummary: fromLocalProcedureSummary});
      const maintenancePlan: MaintenancePlan = new MaintenancePlan();
      maintenancePlan.localProcedureSummary = fromLocalProcedureSummary;
      spyOnProperty(test.component.newMaintenancePlanForm, 'valid').and.returnValue(true);
      spyOn(maintenancePlanApiService, 'createMaintenancePlan').and.returnValue(of(maintenancePlan));
      test.reloadComponent();

      pageObject.getSaveButton().nativeElement.click();
      expect(test.navigateToStateWithDataAndOptions).toHaveBeenCalledWith(
        RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {
          id: 'id',
          selectedTab: 'maintenancePlansTab'
        }, {location: 'replace'});
    });

    it('Should load maintenance plan when provided from a clone action', fakeAsync(() => {
      const idToClone = 'testId';
      const maintenancePlan: MaintenancePlan = new MaintenancePlan();
      maintenancePlan.nomenclatureRef = new NomenclatureRef();
      spyTransitionParams.and.returnValue({id: idToClone});
      spyOn(maintenancePlanApiService, 'cloneMaintenancePlan').and.returnValue(of(maintenancePlan));
      test.component.ngOnInit();
      flush();
      expect(test.component.maintenancePlan).toEqual(maintenancePlan);
    }));
  });

  describe('Nomenclature', () => {
    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.NOMENCLATURE).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(pageObject.getLcDropdown(pageObject.NOMENCLATURE).options.length).toEqual(1);
    });

    describe('When nomenclature is selected', () => {
      let nomenclature: Nomenclature;
      let specialtyRef: SpecialtyRef;
      let nomenclatureClassNameRef: NomenclatureClassNameRef;

      beforeEach(() => {
        nomenclature = createNomenclature();
        specialtyRef = createSpecialtyRef();
        nomenclature.specialtyRefs = [specialtyRef];

        nomenclatureClassNameRef = new NomenclatureClassNameRef();
        nomenclatureClassNameRef.code = 'testCode';
        nomenclatureClassNameRef.text = 'testText';
        nomenclature.nomenclatureClassNameRef = nomenclatureClassNameRef;
      });

      it('Should update the list of Products', () => {
        const searchResults: SearchResult<ItemRef> = new SearchResult<ItemRef>();
        searchResults.results = [createItemRef(), createItemRef()];
        spyOn(maintenancePlanApiService, 'getItemRefs').and.returnValue(of(searchResults));
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getLcDropdown(pageObject.ITEM).options.length).toEqual(2);
      });

      it('Should update the list of ECN', () => {
        console.log('ECN TEST');
        const searchResults = new SearchResult<Asset>();
        searchResults.results = [createAsset(), createAsset()];
        spyOn(maintenancePlanApiService, 'getMedicalEquipmentAssets').and.returnValue(of(searchResults));
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getLcDropdown(pageObject.ECN).options.length).toEqual(2);
      });

      it('Should populate the Device Code', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getDeviceCode().nativeElement.textContent.trim()).toEqual(nomenclature.nomenclatureCode);
      });

      it('Should populate the Life Expectancy', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getLifeExpectancy().nativeElement.textContent.trim()).toEqual('' + nomenclature.lifeExpectancyYearsQty);
      });

      it('Should populate the Risk Level', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getRiskLevel().nativeElement.textContent.trim()).toEqual('' + nomenclature.riskLevel);
      });

      it('Should populate the Specialty', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getSpecialty().nativeElement.textContent.trim()).toEqual(specialtyRef.name);
      });

      it('Should populate the Device Class Name', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getDeviceClassName().nativeElement.textContent.trim()).toEqual(nomenclatureClassNameRef.text);
      });

      it('Should populate the Device Class Code', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getDeviceClassCode().nativeElement.textContent.trim()).toEqual(nomenclatureClassNameRef.code);
      });

      it('Should clear the Product', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getItem().nativeElement.value).toBeFalsy();
      });

      it('Should clear the ECN', () => {
        pageObject.selectNomenclature(nomenclature);
        expect(pageObject.getEcn().nativeElement.value).toBeFalsy();
      });
    });
  });

  describe('Product', () => {
    it('Should be editable once component is ready', () => {
      expect(pageObject.getLcDropdown(pageObject.ITEM).isReadOnly).toBe(false);
    });

    it('Should not be required', () => {
      expect(pageObject.getLcDropdown(pageObject.ITEM).isRequired).toBe(false);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(pageObject.getLcDropdown(pageObject.ITEM).options.length).toBeGreaterThan(0);
    });

    it('Should display the text of enterpriseProductIdentifier - commonModel if commonModel is defined', () => {
      const enterpriseProductIdentifier = 'testEnterpriseProductIdentifier';
      const commonModel = 'testCommonModel';
      const itemRef: ItemRef = {enterpriseProductIdentifier, commonModel} as ItemRef;
      const searchResults: SearchResult<ItemRef> = new SearchResult<ItemRef>();
      searchResults.results = [itemRef];
      spyOn(maintenancePlanApiService, 'getItemRefs').and.returnValue(of(searchResults));
      pageObject.getLcDropdown(pageObject.ITEM).executeNewSearch();
      expect(pageObject.getLcDropdown(pageObject.ITEM).bindLabel).toBe('displayText');
      const expected = `${enterpriseProductIdentifier} - ${commonModel}`;
      expect(pageObject.getLcDropdown(pageObject.ITEM).options[0].displayText).toEqual(expected);
    });

    it('Should display the text of enterpriseProductIdentifier when commonModel is null', () => {
      const enterpriseProductIdentifier = 'testEnterpriseProductIdentifier';
      const itemRef: ItemRef = {enterpriseProductIdentifier} as ItemRef;
      const searchResults: SearchResult<ItemRef> = new SearchResult<ItemRef>();
      searchResults.results = [itemRef];
      spyOn(maintenancePlanApiService, 'getItemRefs').and.returnValue(of(searchResults));
      expect(pageObject.getLcDropdown(pageObject.ITEM).bindLabel).toBe('displayText');
      pageObject.getLcDropdown(pageObject.ITEM).executeNewSearch();
      const expected = `${enterpriseProductIdentifier}`;
      expect(pageObject.getLcDropdown(pageObject.ITEM).options[0].displayText).toEqual(expected);
    });

    describe('When product is selected', () => {
      let itemOption: ItemOption;

      beforeEach(() => {
        itemOption = createItemOption();
      });

      it('Should update the list of ECN', () => {
        const searchResults = new SearchResult<Asset>();
        searchResults.results = [createAsset(), createAsset()];
        spyOn(maintenancePlanApiService, 'getMedicalEquipmentAssets').and.returnValue(of(searchResults));
        pageObject.selectProduct(itemOption);
        expect(pageObject.getLcDropdown(pageObject.ECN).options.length).toEqual(2);
      });

      it('Should populate the Nomenclature', fakeAsync(() => {
        const searchResult = new SearchResult<Nomenclature>();
        const nomenclature = createNomenclature();
        searchResult.results = [nomenclature];
        spyOn(maintenancePlanApiService, 'getNomenclatures').and.returnValue(of(searchResult));
        spyOn(maintenancePlanApiService, 'getNomenclatureByCode').and.returnValue(of(nomenclature));
        flush();
        expect(pageObject.getLcDropdown(pageObject.NOMENCLATURE).lcValue).toEqual(test.component.selectedNomenclature);
      }));

      it('Should clear the ECN', () => {
        pageObject.selectProduct(itemOption);
        expect(pageObject.getEcn().nativeElement.value).toBeFalsy();
      });
    });
  });

  describe('ECN', () => {
    it('Should be available for user with permission to create Local Maintenance Plans', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE).and.returnValue(true);
      expect(pageObject.getEcn()).toBeTruthy();
    });

    it('Should not be available for user without permission to create Local Maintenance Plans', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getEcn()).toBeFalsy();
    });

    it('Should be editable once component is ready', fakeAsync(() => {
      expect(pageObject.getLcDropdown(pageObject.ECN).isReadOnly).toBe(false);
    }));

    it('Should be optional', () => {
      expect(pageObject.getLcDropdown(pageObject.ECN).isRequired).toBe(false);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(pageObject.getLcDropdown(pageObject.ITEM).options.length).toEqual(1);
    });

    it('Should populate the Nomenclature When ECN is selected', () => {
      const assetRef: AssetRef = new AssetRef();
      const nomenclature: Nomenclature = createNomenclature();
      assetRef.nomenclatureRef = nomenclature as NomenclatureRef;
      spyOn(maintenancePlanApiService, 'getNomenclatureById').and.returnValue(of(nomenclature));

      test.component.maintenancePlan.assetRef = assetRef;
      test.component.onAssetSelected(assetRef);
      test.detectChanges();
      expect(test.component.selectedNomenclature.id).toEqual(assetRef.nomenclatureRef.id);
      expect(test.component.maintenancePlan.nomenclatureRef.id).toEqual(assetRef.nomenclatureRef.id);
    });
  });

  describe('Maintenance Responsibility', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.MAINTENANCE_RESPONSIBILITY).isReadOnly).toBe(false);
    });

    it('Should be required', () => {
      expect(pageObject.getLcDropdown(pageObject.MAINTENANCE_RESPONSIBILITY).isRequired).toBe(true);
    });

    it('Should be populated with values from API When page is loaded', () => {
      expect(test.component.maintenanceResponsibilities.length).toEqual(1);
    });
  });

  describe('Maintenance Intervals', () => {
    it('Should be set to the new maintenance plan', () => {
      expect(pageObject.getMaintenancePlanIntervals().maintenancePlan).toBe(test.component.maintenancePlan);
    });

    it('Should use the same form as the maintenance plan', () => {
      expect(pageObject.getMaintenancePlanIntervals().maintenancePlanForm).toBe(test.component.newMaintenancePlanForm);
    });

    it('Should show maintenance intervals in edit', () => {
      expect(pageObject.getMaintenancePlanIntervals().isInEdit).toBe(true);
    });
  });

  describe('Local procedure', () => {

    it('Should be available for user with permission to create Local Maintenance Plans', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE).and.returnValue(true);
      expect(pageObject.getLocalProcedureNumber()).toBeTruthy();
    });

    it('Should not be available for user without permission to create Local Maintenance Plans', fakeAsync(() => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE_SITE).and.returnValue(false);
      test.reloadComponent();
      flush();
      expect(pageObject.getLocalProcedureNumber()).toBeFalsy();
    }));

    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.LOCAL_PROCEDURE).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcDropdown(pageObject.LOCAL_PROCEDURE).isRequired).toBeFalsy();
    });
  });

  describe('Procedure', () => {
    it('Should be editable', () => {
      expect(pageObject.getLcDropdown(pageObject.AGENCY_PROCEDURE).isReadOnly).toBeFalsy();
    });

    it('Should not be required', () => {
      expect(pageObject.getLcDropdown(pageObject.AGENCY_PROCEDURE).isRequired).toBeFalsy();
    });
  });

});
