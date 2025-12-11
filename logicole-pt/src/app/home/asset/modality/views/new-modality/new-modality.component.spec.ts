import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { NewModalityComponent } from './new-modality.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ModalityService} from '../../services/modality.service';
import {ModalityServiceMock} from '../../services/modality.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('NewModalityComponent', () => {
  let component: NewModalityComponent;
  let fixture: ComponentFixture<NewModalityComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule ],
      declarations: [ NewModalityComponent ],
      providers: [
        LoggerService,
        {provide: ModalityService, useClass: ModalityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewModalityComponent);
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

