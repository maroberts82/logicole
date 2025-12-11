import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { RequirementBusinessEventDetailsComponent } from './requirement-business-event-details.component';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {RequirementServiceMock} from '../../../../../../real-property/services/requirements.service.mock';
import {RequirementsService} from '../../../../../../real-property/services/requirements.service';
import {RPRequirementBusinessEvent} from '../../../../models/real-property-models/rp-requirement-business-event.model';
import {ToastrModule} from 'ngx-toastr';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule} from '@lc-test-modules';
import {runA11yTests} from '../../../../../../../spec-helper/a11y-tests.spec';

describe('RequirementBusinessEventDetailsComponent', () => {
  let component: RequirementBusinessEventDetailsComponent;
  let fixture: ComponentFixture<RequirementBusinessEventDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ RequirementBusinessEventDetailsComponent ],
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        HttpTestModule.forRoot()
      ],
      providers: [
        LoggerService,
        {provide: RequirementsService, useClass: RequirementServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
    .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementBusinessEventDetailsComponent);
    component = fixture.componentInstance;
    component.rpRequirementBusinessEvent = new RPRequirementBusinessEvent();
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
