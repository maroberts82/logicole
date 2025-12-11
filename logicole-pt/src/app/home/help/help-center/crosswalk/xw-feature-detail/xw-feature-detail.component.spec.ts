import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {XwFeatureDetailComponent} from './xw-feature-detail.component';
import {LoggerService} from '@lc-logger-service';
import {CrosswalkServiceMock} from '../crosswalk.service.mock';
import {CrosswalkService} from '../crosswalk.service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('XwFeatureDetailComponent', () => {
  let component: XwFeatureDetailComponent;
  let fixture: ComponentFixture<XwFeatureDetailComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ XwFeatureDetailComponent ],
      providers: [
        LoggerService,
        {provide: CrosswalkService, useClass: CrosswalkServiceMock}
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(XwFeatureDetailComponent);
    component = fixture.componentInstance;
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
