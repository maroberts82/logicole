import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CrosswalkComponent} from './crosswalk.component';
import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {CrosswalkService} from './crosswalk.service';
import {CrosswalkServiceMock} from './crosswalk.service.mock';
import {HelpCenterService} from '../help-center.service';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpResourceCacheServiceMock} from '../help-resource-cache.service.mock';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {PxPipe} from '../px.pipe';

describe('CrosswalkComponent', () => {
  let component: CrosswalkComponent;
  let fixture: ComponentFixture<CrosswalkComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ CrosswalkComponent, PxPipe ],
      providers: [
        LoggerService,
        {provide: CrosswalkService, useClass: CrosswalkServiceMock},
        {provide: HelpResourceCacheService, useClass: HelpResourceCacheServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CrosswalkComponent);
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
