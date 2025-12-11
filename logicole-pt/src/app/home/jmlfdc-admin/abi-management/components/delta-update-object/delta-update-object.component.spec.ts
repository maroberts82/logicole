import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaUpdateObjectComponent} from './delta-update-object.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {LcReadonlyLabelValueComponent, LcTextInputComponent} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';

describe('DeltaUpdateObjectComponent', () => {
  let component: DeltaUpdateObjectComponent;
  let fixture: ComponentFixture<DeltaUpdateObjectComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        DeltaUpdateObjectComponent, LcTextInputComponent, LcReadonlyLabelValueComponent
      ],
      providers: [
        LoggerService,
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdateObjectComponent);
    component = fixture.componentInstance;
    component.duoLabel = 'test';
    component.duoDeltaRecord = {test: 'A', test2: 'a'};
    component.duoStagingRecord = {test: 'B', test2: 'b'};
    component.duoLabelPropertyObjectArray = [
      {
        label: 'Test',
        property: 'test'
      },
      {
        label: 'Test 2',
        property: 'test2'
      }
    ];
    component.duoSelectedRecord = {test: 'A'};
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
