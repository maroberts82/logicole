import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { WorkOrderBusinessEventDetailsComponent } from './work-order-business-event-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService, LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../home-components/my-profile.component.spec';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {AuthenticationServiceMock} from '../../../../../../../services/core/authentication.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {WorkOrdersService} from '../../../../../../work-orders/services/work-orders.service';
import {WorkOrdersServiceMock} from '../../../../../../work-orders/services/work-orders.service.mock';
import {WorkOrderBusinessEvent} from '../../../../models/real-property-models/work-order-business-event.model';
import {ToastrModule} from 'ngx-toastr';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {HttpTestModule} from '@lc-test-modules';
import {runA11yTests} from '../../../../../../../spec-helper/a11y-tests.spec';

describe('WorkOrderBusinessEventDetailsComponent', () => {
  let component: WorkOrderBusinessEventDetailsComponent;
  let fixture: ComponentFixture<WorkOrderBusinessEventDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ WorkOrderBusinessEventDetailsComponent ],
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        HttpTestModule.forRoot()
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock}
      ]
    })
    .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(WorkOrderBusinessEventDetailsComponent);
    component = fixture.componentInstance;
    component.workOrderBusinessEvent = new WorkOrderBusinessEvent();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
