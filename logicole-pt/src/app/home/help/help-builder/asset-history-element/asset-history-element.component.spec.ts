import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetHistoryElementComponent } from './asset-history-element.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';

describe('AssetHistoryElementComponent', () => {
  let component: AssetHistoryElementComponent;
  let fixture: ComponentFixture<AssetHistoryElementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ AssetHistoryElementComponent ],
      providers: [
        {provide: LoggerService, useClass: LoggerService},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetHistoryElementComponent);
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
