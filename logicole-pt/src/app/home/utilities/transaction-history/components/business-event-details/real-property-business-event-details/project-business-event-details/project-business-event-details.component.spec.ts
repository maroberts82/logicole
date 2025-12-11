import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProjectBusinessEventDetailsComponent} from './project-business-event-details.component';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {ProjectService} from '../../../../../../real-property/services/project.service';
import {ProjectServiceMock} from '../../../../../../real-property/services/project.service.mock';
import {RPProjectBusinessEvent} from '../../../../models/real-property-models/rp-project-business-event.model';
import {HttpTestModule} from '@lc-test-modules';
import {runA11yTests} from '../../../../../../../spec-helper/a11y-tests.spec';
import {DatePipe} from '@angular/common';

describe('ProjectBusinessEventDetailsComponent', () => {
  let component: ProjectBusinessEventDetailsComponent;
  let fixture: ComponentFixture<ProjectBusinessEventDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ ProjectBusinessEventDetailsComponent ],
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        HttpTestModule.forRoot()
      ],
      providers: [
        LoggerService, DatePipe,
        {provide: ProjectService, useClass: ProjectServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
    .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectBusinessEventDetailsComponent);
    component = fixture.componentInstance;
    component.rpProjectBusinessEvent = new RPProjectBusinessEvent();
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
