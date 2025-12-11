import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { HelpLaunchComponent } from './help-launch.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../help-center.service';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';

describe('HelpLaunchComponent', () => {
  let component: HelpLaunchComponent;
  let fixture: ComponentFixture<HelpLaunchComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ HelpLaunchComponent ],
      providers: [
        LoggerService,
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ]
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpLaunchComponent);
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
