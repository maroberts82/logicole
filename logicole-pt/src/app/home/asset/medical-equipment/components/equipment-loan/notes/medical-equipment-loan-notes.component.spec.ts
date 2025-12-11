import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MedicalEquipmentLoanNotesComponent} from './medical-equipment-loan-notes.component';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule} from '@lc-test-modules';
import {LcDataWrapperComponent} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {MedicalEquipmentApiServiceMock} from '../../../services/medical-equipment-api.service.mock';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {MedicalEquipmentServiceMock} from '../../../services/medical-equipment.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {MedicalEquipmentAssetLoan} from '../../../models/medical-equipment-asset-loan.model';

describe('MedicalEquipmentLoanNotesComponent', () => {
  let component: MedicalEquipmentLoanNotesComponent;
  let fixture: ComponentFixture<MedicalEquipmentLoanNotesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot()
      ],
      declarations: [
        MedicalEquipmentLoanNotesComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        ArraySortPipePipe,
        StringArrayCaseInsensitiveSortPipe,
        {provide: MedicalEquipmentApiService, useClass: MedicalEquipmentApiServiceMock},
        {provide: MedicalEquipmentService, useClass: MedicalEquipmentServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MedicalEquipmentLoanNotesComponent);
    component = fixture.componentInstance;
    component.medicalEquipmentService.selectedMELoan = new MedicalEquipmentAssetLoan();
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
