import {DebugElement} from '@angular/core';
import {By} from '@angular/platform-browser';
import {
  LcAttachmentsComponent,
  LcDateInputComponent,
  LcNumberInputComponent,
  LcReadonlyLabelValueComponent,
  LcSearchFiltersComponent,
  LcStatusFilterComponent,
  LcTextAreaInputComponent,
  LcTextInputComponent,
  LcYesNoFilterComponent
} from '@lc-common-components';
import {ComponentTestUtility} from './lc-component-test-utility';
import {ComponentFixture, TestBed} from '@angular/core/testing';
import {LcDropdownComponent} from '../form-inputs/lc-dropdown/lc-dropdown.component';
import {LcDateRangeFilterComponent} from '../lc-search/lc-date-range-filter/lc-date-range-filter.component';
import {FacetConfigurationAndOptions} from '../../models/facet-configuration-and-options.model';
import {LcSwitchComponent} from '../lc-switch/lc-switch.component';
import {LcDatetimeInputComponent} from '../form-inputs/lc-datetime-input/lc-datetime-input.component';
import {LcTabComponent} from '../lc-tabs/lc-tab/lc-tab.component';
import {LcTabsComponent} from '../lc-tabs/lc-tabs.component';

export class BasePageObject<T> {
  protected test: ComponentTestUtility<T>;
  protected fixture: ComponentFixture<T>;

  constructor() {
    this.test = TestBed.inject(ComponentTestUtility);
    this.fixture = this.test.fixture;
  }

  public getLcDropdown(id: string): LcDropdownComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[inputId='${id}']`));
    return debugElement.injector.get(LcDropdownComponent);
  }

  public getLcTextInput(id: string): LcTextInputComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[inputId='${id}']`));
    return debugElement.injector.get(LcTextInputComponent);
  }

  public getLcTextAreaInput(id: string): LcTextAreaInputComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[inputId='${id}']`));
    return debugElement.injector.get(LcTextAreaInputComponent);
  }

  public getLcReadonlyLabelValue(id: string): LcReadonlyLabelValueComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`#${id}`));
    return debugElement.injector.get(LcReadonlyLabelValueComponent);
  }

  public getLcDateInput(id: string): LcDateInputComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[inputId='${id}']`));
    return debugElement.injector.get(LcDateInputComponent);
  }

  public getLcDatetimeInput(id: string): LcDatetimeInputComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[inputId='${id}']`));
    return debugElement.injector.get(LcDatetimeInputComponent);
  }

  public getLcNumberInput(id: string): LcNumberInputComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[inputId='${id}']`));
    return debugElement.injector.get(LcNumberInputComponent);
  }

  public getLcAttachments(): LcAttachmentsComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`lc-attachments`));
    return debugElement.injector.get(LcAttachmentsComponent);
  }

  public getLcTabs(): LcTabsComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`lc-tabs`));
    return debugElement.injector.get(LcTabsComponent);
  }

  public getLcTab(id: string): LcTabComponent {
    const tabs = this.getLcTabs();
    return tabs.tabComponentQueryList.find(tab => tab.tabId === id);
  }

  public getDateRangeFilter(id: string): LcDateRangeFilterComponent {
    return this.fixture.debugElement.query(By.css(`lc-date-range-filter[filterId=${id}]`)).injector.get(LcDateRangeFilterComponent);
  }

  public getYesNoFilter(id: string): LcYesNoFilterComponent {
    return this.fixture.debugElement.query(By.css(`lc-yes-no-filter[filterId=${id}]`)).injector.get(LcYesNoFilterComponent);
  }

  public getStatusFilter(id: string): LcStatusFilterComponent {
    return this.fixture.debugElement.query(By.css(`lc-status-filter[id=${id}]`)).injector.get(LcStatusFilterComponent);
  }

  public getSearchFilters(): LcSearchFiltersComponent {
    return this.fixture.debugElement.query(By.directive(LcSearchFiltersComponent)).injector.get(LcSearchFiltersComponent);
  }

  public getFacet(identifier: string): FacetConfigurationAndOptions {
    const searchFilters = this.getSearchFilters();

    if (searchFilters && searchFilters.facets && searchFilters.facets.length > 0) {
      for (const facet of searchFilters.facets) {
        if (facet.config.aggregationIdentifier === identifier) {
          return facet;
        }
      }
    }

    return null;
  }

  public getLcSwitch(id: string): LcSwitchComponent {
    const debugElement: DebugElement = this.fixture.debugElement.query(By.css(`[switchId='${id}']`));
    return debugElement.injector.get(LcSwitchComponent);
  }

  public getButton(id: string) {
    return this.getElement(id);
  }

  public getTab(id: string) {
    return this.getElement(id);
  }

  public getElement(id: string) {
    return this.fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  public changeFieldValue(id: string, value: number): DebugElement {
    const fieldUnderTest: DebugElement = this.getElement(id);
    fieldUnderTest.nativeElement.value = value;
    fieldUnderTest.nativeElement.dispatchEvent(new Event('input', {bubbles: true, cancelable: true}));
    fieldUnderTest.nativeElement.dispatchEvent(new Event('change', {bubbles: true, cancelable: true}));
    fieldUnderTest.nativeElement.dispatchEvent(new Event('keyup'));
    this.test.detectChanges();
    return fieldUnderTest;
  }
}
