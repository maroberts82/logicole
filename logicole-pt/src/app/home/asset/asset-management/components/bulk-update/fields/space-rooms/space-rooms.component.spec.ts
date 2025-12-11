import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SpaceRoomsComponent} from './space-rooms.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {AssetManagementBulkUpdateServiceMock} from '../../../../services/asset-management-bulk-update.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {DatePipe} from '@angular/common';
import {SpaceService} from '../../../../../../real-property/services/space.service';
import {SpaceServiceMock} from '../../../../../../real-property/services/space.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('SpaceRoomsComponent', () => {
  let component: SpaceRoomsComponent;
  let fixture: ComponentFixture<SpaceRoomsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        SpaceRoomsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        DatePipe,
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceRoomsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
