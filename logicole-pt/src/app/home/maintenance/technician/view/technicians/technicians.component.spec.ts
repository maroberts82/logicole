import {TechniciansComponent} from './technicians.component';
import {BasePageObject, ComponentTestUtility, describeComponentTests} from '@lc-test-modules';
import {TechnicianTestModule} from '../../test/technician-test.module';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {TestBed} from '@angular/core/testing';
import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';

class TechniciansPageObject extends BasePageObject<TechniciansComponent> {
  public getNewButton(): DebugElement {
    return this.fixture.debugElement.query(By.css('#newTechnician'));
  }

  public searchOnText(text: string) {
    this.test.component.searchInput.searchText = text;
    this.getSearchButton().click();
    this.test.detectChanges();
  }

  public getSearchButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#searchButton');
  }

  public getRefreshButton() {
    return this.fixture.debugElement.nativeElement.querySelector('#refresh_technicianDataWrapper');
  }
}


describe('TechniciansComponent', () => {
  let test: ComponentTestUtility<TechniciansComponent>;
  let pageObject: TechniciansPageObject;

  describeComponentTests(TechniciansComponent, TechnicianTestModule.forRoot(), () => {
    test = TestBed.inject(ComponentTestUtility);
    pageObject = new TechniciansPageObject();
  });

  describe('New Technician Button', () => {
    it('Should navigate to new technician When clicked', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_CREATE).and.returnValue(true);
      test.initializeComponent();
      pageObject.getNewButton().nativeElement.click();
      expect(test.navigateToState).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_TECHNICIAN_NEW);
    });

    it('Should not exist when NOT allowed to create a technician', () => {
      test.checkElements.withArgs(ElementConstants.MAINTENANCE_TECHNICIAN_CREATE).and.returnValue(false);
      test.initializeComponent();
      expect(pageObject.getNewButton()).toBeFalsy();
    });
  });

  describe('Search Results', () => {
    beforeEach(() => {
      test.initializeComponent();
    });
    it('Should default to no records When initialized', () => {
      expect(test.component.displayTechnicians).toBeFalsy();
    });

    describe('Refresh Button', () => {
      it('Should Exist', () => {
        expect(pageObject.getRefreshButton()).toBeTruthy();
      });
    });

    it('Should navigate to detail page when trying to view Technician details', () => {
      const id = '123';
      test.component.viewTechnician(id);
      expect(test.navigateToStateWithDataParameters).toHaveBeenCalledWith(RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS, {id});
    });
  });
});
