import {TestBed} from '@angular/core/testing';
import {MedicalEquipmentMaintenanceProceduresComponent} from './medical-equipment-maintenance-procedures.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {MaintenanceProcedureTestModule} from '../../test/maintenance-procedure-test.module';
import {of} from 'rxjs';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import Spy = jasmine.Spy;


class MedicalEquipmentMaintenanceProceduresPageObject extends BasePageObject<MedicalEquipmentMaintenanceProceduresComponent> {
  public readonly SEARCH_BUTTON: string = 'searchButton';
  public readonly NEW_BUTTON: string = 'newMaintenanceProcedure';
  public readonly REFRESH_BUTTON: string = 'refresh_maintenanceProcedureDataWrapper';
  public readonly CLEAR_BUTTON: string = 'clearButton';
  public readonly VERSION_DATE_FILTER: string = 'versionDateFilter';
  public readonly STATUS_FILTER: string = 'statusFilter';
  public readonly DRAFT_FILTER: string = 'draftFilter';

  public getRefreshButton() {
    return this.getButton(this.REFRESH_BUTTON);
  }

  public searchOnText(text: string) {
    this.test.component.searchInput.searchText = text;
    this.getButton(this.SEARCH_BUTTON).click();
    this.test.detectChanges();
  }
}


describe('MedicalEquipmentMaintenanceProceduresComponent', () => {
  let test: ComponentTestUtility<MedicalEquipmentMaintenanceProceduresComponent>;
  let pageObject: MedicalEquipmentMaintenanceProceduresPageObject;
  let maintenanceProcedureApiService: MaintenanceProcedureApiService;
  let getMaintenanceProcedureSearchResults: Spy;

  describeComponentTests(MedicalEquipmentMaintenanceProceduresComponent, MaintenanceProcedureTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new MedicalEquipmentMaintenanceProceduresPageObject();
    maintenanceProcedureApiService = TestBed.inject(MaintenanceProcedureApiService);
    test.checkElements.and.returnValue(true);
    getMaintenanceProcedureSearchResults = spyOn(maintenanceProcedureApiService, 'getMaintenanceProcedureSearchResults');
    getMaintenanceProcedureSearchResults.and.callThrough();

    test.initializeComponent();
  });

  describe('New Maintenance Procedure Button', () => {
    it('Should navigate to new maintenance procedure When clicked', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_CREATE).and.returnValue(true);
      test.reloadComponent();
      pageObject.getButton(pageObject.NEW_BUTTON).click();
      expect(test.navigateToState).toHaveBeenCalledWith(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_NEW);
    });

    it('Should not exist when NOT allowed to create a maintenance procedure', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_PROCEDURE_CREATE).and.returnValue(false);
      test.reloadComponent();
      expect(pageObject.getButton(pageObject.NEW_BUTTON)).toBeFalsy();
    });
  });

  describe('Search Results', () => {
    describe('Refresh Button', () => {
      it('Should Exist', () => {
        expect(pageObject.getRefreshButton()).toBeTruthy();
      });
    });

    it('Should navigate to detail page when trying to view Maintenance Procedure details', () => {
      const id = '123';
      test.component.viewMaintenanceProcedure(id);
      expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id});
    });
  });

  describe('Pre-defined Search', () => {
    it('Should contain the search text', (done) => {
      pageObject.searchOnText('test');
      getMaintenanceProcedureSearchResults.and.callFake((searchInput) => {
        expect(searchInput.searchText).toBe('test');
        done();
        return of();
      });

      test.component.onSearch();
    });

    it('Should clear search filters and results when clear is clicked', () => {
      pageObject.searchOnText('test');
      pageObject.getButton(pageObject.CLEAR_BUTTON).click();
      test.detectChanges();
      expect(test.component.searchInput.searchText).toBeFalsy();
      expect(test.component.searchInput.searchCriteria).toEqual([]);
      expect(test.component.maintenanceProcedureDataWrapper.displayedDataList.length).toBe(0);
    });

    it('Enter at least 3 characters in the search text box or enter a Version Date in the Search Options', () => {
      pageObject.getButton(pageObject.SEARCH_BUTTON).click();
      test.detectChanges();
      expect(test.warningMsg).toHaveBeenCalledWith('Enter at least 3 characters in the search text box or enter a Version Date in the Search Options');
      expect(getMaintenanceProcedureSearchResults).toHaveBeenCalledTimes(0);
    });

    describe('Modified Date On/After Filter', () => {
      it('Should exist', () => {
        expect(pageObject.getDateRangeFilter(pageObject.VERSION_DATE_FILTER).configuredFieldName).toBe('modifiedDate');
        expect(pageObject.getDateRangeFilter(pageObject.VERSION_DATE_FILTER).filterName).toBe('Version Date (YYYY-MM-DD - YYYY-MM-DD)');
      });

      it('Should update search upon change of revised date filter', () => {
        pageObject.searchOnText('test');
        pageObject.getDateRangeFilter(pageObject.VERSION_DATE_FILTER).onDateRangeChange([]);
        expect(getMaintenanceProcedureSearchResults).toHaveBeenCalledTimes(2);
      });
    });

    describe('Status Filter', () => {
      it('Should exist', () => {
        expect(pageObject.getStatusFilter(pageObject.STATUS_FILTER).configuredFieldName).toBe('isActive');
        expect(pageObject.getStatusFilter(pageObject.STATUS_FILTER).filterName).toBe('Status');
      });

      it('Should default to Yes', () => {
        expect(pageObject.getStatusFilter(pageObject.STATUS_FILTER).isActiveSelected()).toBe(true);
      });

      it('Should update search upon change of revised date filter', () => {
        pageObject.searchOnText('test');
        pageObject.getStatusFilter(pageObject.STATUS_FILTER).selectActive();
        expect(getMaintenanceProcedureSearchResults).toHaveBeenCalledTimes(2);
      });
    });

    describe('Draft Filter', () => {
      it('Should exist', () => {
        expect(pageObject.getYesNoFilter(pageObject.DRAFT_FILTER).configuredFieldName).toBe('isDraft');
        expect(pageObject.getYesNoFilter(pageObject.DRAFT_FILTER).filterName).toBe('Draft');
      });

      it('Should default to All', () => {
        expect(pageObject.getYesNoFilter(pageObject.DRAFT_FILTER).isAllSelected()).toBe(true);
      });

      it('Should update search upon change of revised date filter', () => {
        pageObject.searchOnText('test');
        pageObject.getYesNoFilter(pageObject.DRAFT_FILTER).onYesClick();
        expect(getMaintenanceProcedureSearchResults).toHaveBeenCalledTimes(2);
      });
    });

  });
  describe('Search Facets', () => {
    const FACETS = [{
      name: 'procedureTitle',
      label: 'Procedure Title'
    }, {
      name: 'author',
      label: 'Author'
    }, {
      name: 'managedBy',
      label: 'Managed By'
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
      expect(getMaintenanceProcedureSearchResults).toHaveBeenCalled();
    });
  });
});
