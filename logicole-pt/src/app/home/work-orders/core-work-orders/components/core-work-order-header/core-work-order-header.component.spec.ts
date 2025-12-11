import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CoreWorkOrderHeaderComponent} from './core-work-order-header.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '../../../../../services/core';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {WorkOrderDomainElementDirective} from '../../directives/work-order-domain-element.directive';
import {WorkOrderDomainDirective} from '../../directives/work-order-domain.directive';
import {CoreWorkOrderApiServiceMock} from '../../services/core-work-order-api.service.mock';
import {CoreWorkOrderServiceMock} from '../../services/core-work-order.service.mock';

describe('CoreWorkOrderHeaderComponent', () => {
  let component: CoreWorkOrderHeaderComponent;
  let fixture: ComponentFixture<CoreWorkOrderHeaderComponent>;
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
      declarations: [
        CoreWorkOrderHeaderComponent,
        WorkOrderDomainElementDirective,
        WorkOrderDomainDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CoreWorkOrderHeaderComponent);
    component = fixture.componentInstance;
    component.workOrderApiService = new CoreWorkOrderApiServiceMock();
    component.workOrderService = new CoreWorkOrderServiceMock();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
