import {MaintenancePlansComponent} from './maintenance-plans.component';
import {MaintenancePlanTestModule} from '../../test/maintenance-plan-test.module';
import {TestBed} from '@angular/core/testing';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {By} from '@angular/platform-browser';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {NomenclatureRef} from '../../../../asset/classification/nomenclature/models/nomenclature-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {of} from 'rxjs';
import {SearchResult} from '../../../../../models/search-result.model';
import {UserProfileRef} from '../../../../../models/user-profile-ref.model';
import {Metadata} from '../../../../../models/metadata.model';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {DebugElement} from '@angular/core';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';
import Spy = jasmine.Spy;


class MaintenancePlansPageObject extends BasePageObject<MaintenancePlansComponent> {

  public readonly REVISION_DATE_FILTER: string = 'revisedDate';

  public getNewButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#createNewMaintenancePlan');
  }

  public getSearchButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#searchButton');
  }

  public getWrapperRows() {
    return this.fixture.debugElement.queryAll(By.css('#maintenancePlanDataWrapperTable tbody tr'));
  }

  public getRefreshButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#refresh_maintenancePlanDataWrapper');
  }

  public getClearButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#clearButton'));
  }

  public searchOnText(text: string) {
    this.test.component.searchInput.searchText = text;
    this.getSearchButton().click();
    this.test.detectChanges();
  }

  public refreshSearch() {
    this.getRefreshButton().click();
    this.test.detectChanges();
  }
}


describe('MaintenancePlansComponent', () => {
  let test: ComponentTestUtility<MaintenancePlansComponent>;
  let pageObject: MaintenancePlansPageObject;
  let maintenancePlanApiService: MaintenancePlanApiService;
  let getMaintenancePlanSearchResults: Spy;

  const maintenancePlan: MaintenancePlan = new MaintenancePlan({
    id: 'test1',
    nomenclatureRef: new NomenclatureRef({id: 'n1', nomenclatureText: 'Nom 1', nomenclatureCode: 'n1'}),
    assetRef: null,
    itemRef: null,
    isAgencyLevel: false,
    maintenanceResponsibility: 'Other',
    procedureSummary: new MedicalEquipmentMaintenanceProcedureSummary(),
    localProcedureSummary: new MedicalEquipmentMaintenanceProcedureSummary(),


    managedByNodeRef: new OrganizationRef({id: 'org1', name: 'Org 1'} as OrganizationRef),

    createdByUserProfileRef: new UserProfileRef(),
    _metadata: new Metadata(),
    maintenanceIntervals: [],
    revisedByUserProfileRef: new UserProfileRef()
  });

  describeComponentTests(MaintenancePlansComponent, MaintenancePlanTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MaintenancePlansPageObject();
    maintenancePlanApiService = TestBed.inject(MaintenancePlanApiService);
    getMaintenancePlanSearchResults = spyOn(maintenancePlanApiService, 'getMaintenancePlanSearchResults');
    getMaintenancePlanSearchResults.and.callThrough();
    test.checkElements.and.returnValue(true);
    test.initializeComponent();
  });

  describe('New Maintenance Plan Button', () => {
    it('Should navigate to new maintenance plan When clicked', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE).and.returnValue(true);
      test.reloadComponent();
      pageObject.getNewButton().click();
      expect(test.navigateToState).toHaveBeenCalledWith(RouteConstants.NEW_MAINTENANCE_PLAN);
    });

    it('Should not exist when NOT allowed to create a maintenance Plan', () => {
      test.checkElements.withArgs(ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getNewButton()).toBeFalsy();
    });
  });

  describe('Pre-defined Search', () => {
    it('Should contain the search text', (done) => {
      pageObject.searchOnText('test');
      getMaintenancePlanSearchResults.and.callFake((searchInput) => {
        expect(searchInput.searchText).toBe('test');
        done();
        return of();
      });

      test.component.onSearch();
    });

    it('Enter at least 3 characters in the search text box or enter a Revised Date in the Search Options', () => {
      pageObject.getSearchButton().click();
      test.detectChanges();
      expect(test.warningMsg).toHaveBeenCalledWith('Enter at least 3 characters in the search text box or enter a Revised Date in the Search Options');
      expect(getMaintenancePlanSearchResults).toHaveBeenCalledTimes(0);
    });

    it('Should search when Revised Date range provided', () => {
      pageObject.getDateRangeFilter(pageObject.REVISION_DATE_FILTER).onDateRangeChange([new Date(), new Date()]);
      test.detectChanges();
      expect(getMaintenancePlanSearchResults).toHaveBeenCalledTimes(1);
    });

    it('Should contain a date range filter for Revised Date', (done) => {
      pageObject.getDateRangeFilter(pageObject.REVISION_DATE_FILTER).onDateRangeChange([new Date(), new Date()]);
      test.detectChanges();
      expect(pageObject.getDateRangeFilter(pageObject.REVISION_DATE_FILTER).configuredFieldName).toBe('revisedDate');
      expect(pageObject.getDateRangeFilter(pageObject.REVISION_DATE_FILTER).filterName).toBe('Revised Date');

      getMaintenancePlanSearchResults.and.callFake((searchInput) => {
        expect(searchInput.searchCriteria[0].propName).toBe('revisedDate');
        done();
        return of();
      });

      test.component.onSearch();
    });

    it('Should update search upon change of revised date filter', () => {
      pageObject.searchOnText('test');
      pageObject.getDateRangeFilter(pageObject.REVISION_DATE_FILTER).onDateRangeChange([]);
      expect(getMaintenancePlanSearchResults).toHaveBeenCalled();
    });

    it('Should clear search filters and results when clear is clicked', () => {
      pageObject.searchOnText('test');
      pageObject.getClearButton().nativeElement.click();
      test.detectChanges();
      expect(test.component.searchInput.searchText).toBeFalsy();
      expect(test.component.searchInput.searchCriteria).toEqual([]);
      expect(test.component.displayMaintenancePlans.length).toBe(0);
    });
  });

  describe('Search Facets', () => {
    const FACETS = [{
      name: 'nomenclature',
      label: 'Nomenclature'
    }, {
      name: 'product',
      label: 'Product'
    }, {
      name: 'ecn',
      label: 'ECN'
    }, {
      name: 'managedBy',
      label: 'Managed By'
    }, {
      name: 'revisedBy',
      label: 'Revised By'
    }];

    beforeEach(() => {
      pageObject.searchOnText('test');
    });

    FACETS.forEach((facetUnderTest) => {
      it('Should display facet for ' + facetUnderTest.label, () => {
        const facet: FacetConfigurationAndOptions = pageObject.getFacet(facetUnderTest.name);
        expect(facet.config.displayLabel).toBe(facetUnderTest.label);
        expect(facet.config.aggregationIdentifier).toBe(facetUnderTest.name);
        expect(facet.config.elasticSearchFieldName).toBe(facetUnderTest.name);
        expect(facet.config.initializeAsCollapsed).toBe(false);
        expect(facet.config.isDisplayed).toBe(true);
      });
    });

    it('Should update search on selection of a facet', () => {
      pageObject.getSearchFilters().searchFiltersUpdated.emit([]);
      expect(getMaintenancePlanSearchResults).toHaveBeenCalled();
    });
  });

  describe('Search Results', () => {
    it('Should default to no records When initialized', () => {
      expect(test.component.displayMaintenancePlans.length).toBe(0);
    });

    it('Should populate search results When search button clicked', () => {
      pageObject.searchOnText('test');
      expect(pageObject.getWrapperRows().length).toBeGreaterThan(0);
    });

    describe('Refresh Button', () => {
      it('Should Exist', () => {
        expect(pageObject.getRefreshButton()).toBeTruthy();
      });

      it('Should navigate to detail page when trying to view a maintenance plan', () => {
        const id = '123';
        test.component.viewMaintenancePlan(id);
        expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_PLAN_DETAILS, {id});
      });

      it('Should update the facets based on the search results', () => {
        const updateSearchResults = spyOn(pageObject.getSearchFilters(), 'updateSearchFilters');
        pageObject.searchOnText('test');
        expect(updateSearchResults).toHaveBeenCalled();
      });
    });

    function createSearchResults(maintenancePlans: MaintenancePlan[]) {
      return of(new SearchResult({
        aggregations: [],
        limit: 1000,
        results: maintenancePlans,
        total: maintenancePlans.length
      }));
    }

    function whenGetMaintenancePlanSearchResultsThenReturnMaintenancePlans(maintenancePlans: MaintenancePlan[]) {
      getMaintenancePlanSearchResults.and.returnValue(createSearchResults(maintenancePlans));
    }
  });
});
