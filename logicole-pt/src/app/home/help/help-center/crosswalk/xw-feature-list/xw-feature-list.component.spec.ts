import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {XwFeatureListComponent} from './xw-feature-list.component';
import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CrosswalkService} from '../crosswalk.service';
import {CrosswalkServiceMock} from '../crosswalk.service.mock';
import {XwImageComponent} from '../xw-image/xw-image.component';
import {PxPipe} from '../../px.pipe';

describe('XwFeatureListComponent', () => {
  let component: XwFeatureListComponent;
  let fixture: ComponentFixture<XwFeatureListComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ XwFeatureListComponent, PxPipe ],
      providers: [
        LoggerService,
        {provide: CrosswalkService, useClass: CrosswalkServiceMock}
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(XwFeatureListComponent);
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
