import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NotesAttachmentsButtonsComponent} from './notes-attachments-buttons.component';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../services/request.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {LoggerService, NotificationService} from '@lc-services/*';
import {EquipmentRequest} from '../../models/equipment-request.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';

describe('NotesAttachmentsButtonsComponent', () => {
  let component: NotesAttachmentsButtonsComponent;
  let fixture: ComponentFixture<NotesAttachmentsButtonsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [NotesAttachmentsButtonsComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: RequestService, useClass: RequestServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.request = new EquipmentRequest();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NotesAttachmentsButtonsComponent);
    component = fixture.componentInstance;
    component.name = 'Some Test Name';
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
