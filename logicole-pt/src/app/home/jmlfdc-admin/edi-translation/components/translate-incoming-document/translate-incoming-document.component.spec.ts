import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TranslateIncomingDocumentComponent} from './translate-incoming-document.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {EdiTranslationApiService} from '../../services/edi-translation-api.service';
import {EdiTranslationApiServiceMock} from '../../services/edi-translation-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {EdiInboundTranslationService} from '../../services/edi-inbound-translation.service';

describe('TranslateIncomingDocumentComponent', () => {
  let component: TranslateIncomingDocumentComponent;
  let fixture: ComponentFixture<TranslateIncomingDocumentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, CommonComponentsModule],
      declarations: [TranslateIncomingDocumentComponent],
      providers: [
        LoggerService,
        EdiInboundTranslationService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EdiTranslationApiService, useClass: EdiTranslationApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],

    });
    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TranslateIncomingDocumentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
