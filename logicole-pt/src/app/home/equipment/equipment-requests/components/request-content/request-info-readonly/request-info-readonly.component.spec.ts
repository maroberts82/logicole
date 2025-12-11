import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequestInfoReadonlyComponent} from './request-info-readonly.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {LcReadonlyLabelValueComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {RequestType} from '../../../models/request-type.model';
import {RequestReason} from '../../../models/request-reason.model';

describe('RequestInfoReadonlyComponent', () => {
  let component: RequestInfoReadonlyComponent;
  let fixture: ComponentFixture<RequestInfoReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        RequestInfoReadonlyComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [
        LoggerService,
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
    requestService.request.requestInformation.requestType = new RequestType({code: 'code', name: 'name'});
    requestService.request.requestInformation.requestReason = new RequestReason({code: 'code', name: 'name', mask: 'mask'});
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequestInfoReadonlyComponent);
    component = fixture.componentInstance;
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
  }), 10000);
});
