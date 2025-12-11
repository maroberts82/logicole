import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaUpdatePackagingComponent} from './delta-update-packaging.component';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {PackagingControlComponent} from '../packaging-control/packaging-control.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('DeltaUpdatePackagingComponent', () => {
  let component: DeltaUpdatePackagingComponent;
  let fixture: ComponentFixture<DeltaUpdatePackagingComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot()
      ],
      declarations: [
        DeltaUpdatePackagingComponent,
        PackagingControlComponent,
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdatePackagingComponent);
    component = fixture.componentInstance;
    component.dupDeltaRecord = {
      recordIdentifier: 'A',
      packaging: [{enterprisePackageIdentifier: 'test1'}, {enterprisePackageIdentifier: 'test2'}]
    };
    component.dupStagingRecord = {
      recordIdentifier: 'B',
      packaging: [{enterprisePackageIdentifier: 'test3'}, {enterprisePackageIdentifier: 'test4'}]
    };
    component.dupSelectedRecord = {
      recordIdentifier: 'A',
      packaging: [{enterprisePackageIdentifier: 'test1'}, {enterprisePackageIdentifier: 'test2'}]
    };
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
