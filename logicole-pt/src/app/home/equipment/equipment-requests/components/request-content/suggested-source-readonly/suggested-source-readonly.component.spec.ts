import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SuggestedSourceReadonlyComponent} from './suggested-source-readonly.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcReadonlyLabelValueComponent, LcSingleAttachmentComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {NO_ERRORS_SCHEMA} from '@angular/core';

describe('SuggestedSourceReadonlyComponent', () => {
  let component: SuggestedSourceReadonlyComponent;
  let fixture: ComponentFixture<SuggestedSourceReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SuggestedSourceReadonlyComponent,
        LcReadonlyLabelValueComponent,
        LcSingleAttachmentComponent
      ],
      providers: [
        LoggerService,
        {provide: RequestService, useClass: RequestServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SuggestedSourceReadonlyComponent);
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
