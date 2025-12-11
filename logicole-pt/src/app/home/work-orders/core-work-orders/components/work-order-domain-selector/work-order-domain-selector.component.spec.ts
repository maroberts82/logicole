import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {WorkOrderDomainSelectorComponent} from './work-order-domain-selector.component';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('WorkOrderDomainSelectorComponent', () => {
  let component: WorkOrderDomainSelectorComponent;
  let fixture: ComponentFixture<WorkOrderDomainSelectorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        DirectivesModule,
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [WorkOrderDomainSelectorComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderDomainSelectorComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
