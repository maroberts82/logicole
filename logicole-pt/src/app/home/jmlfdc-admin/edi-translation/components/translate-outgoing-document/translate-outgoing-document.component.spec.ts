import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TranslateOutgoingDocumentComponent} from './translate-outgoing-document.component';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {EdiTranslationApiService} from '../../services/edi-translation-api.service';
import {EdiTranslationApiServiceMock} from '../../services/edi-translation-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {EdiOutboundTranslationService} from '../../services/edi-outbound-translation.service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('TranslateOutgoingDocumentComponent', () => {
  let component: TranslateOutgoingDocumentComponent;
  let fixture: ComponentFixture<TranslateOutgoingDocumentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, CommonComponentsModule],
      declarations: [TranslateOutgoingDocumentComponent],
      providers: [
        LoggerService,
        EdiOutboundTranslationService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EdiTranslationApiService, useClass: EdiTranslationApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TranslateOutgoingDocumentComponent);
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
