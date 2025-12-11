import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProjectImpactsComponent} from './project-impacts.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../models/project.model';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ProjectImpactsComponent', () => {
  let component: ProjectImpactsComponent;
  let fixture: ComponentFixture<ProjectImpactsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [ ProjectImpactsComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectImpactsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
    component.project = new Project();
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
