import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetHistoryCellComponent } from './asset-history-cell.component';
import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';

describe('AssetHistoryCellComponent', () => {
  let component: AssetHistoryCellComponent;
  let fixture: ComponentFixture<AssetHistoryCellComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ AssetHistoryCellComponent ],
      providers: [
        {provide: LoggerService, useClass: LoggerService},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetHistoryCellComponent);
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
