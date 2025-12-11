import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ModalityMainCardComponent } from './modality-main-card.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {AssetClassificationApiService} from '../../../classification/services/asset-classification-api.service';
import {AssetClassificationApiServiceMock} from '../../../classification/services/asset-classification-api.service.mock';
import {ModalityService} from '../../services/modality.service';
import {ModalityServiceMock} from '../../services/modality.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('ModalityMainCardComponent', () => {
  let component: ModalityMainCardComponent;
  let fixture: ComponentFixture<ModalityMainCardComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule ],
      declarations: [ ModalityMainCardComponent ],
      providers: [
        LoggerService,
        {provide: ModalityService, useClass: ModalityServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ModalityMainCardComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
