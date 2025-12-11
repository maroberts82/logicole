import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectAssignComponent} from './project-assign.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('ProjectAssignComponent', () => {
  let component: ProjectAssignComponent;
  let fixture: ComponentFixture<ProjectAssignComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
      ],
      declarations: [
        ProjectAssignComponent,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectAssignComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
//    component.project = new Project();
//    component.collapsed = false;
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

