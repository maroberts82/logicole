import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcUserRequestParticipantsMessageBoxComponent} from './lc-user-request-participants-message-box.component';
import {ModalModule} from 'ngx-bootstrap/modal';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {UserRequirement} from '../../../models/user-requirement.model';

describe('LcUserRequestParticipantsMessageBoxComponent', () => {
  let component: LcUserRequestParticipantsMessageBoxComponent;
  let fixture: ComponentFixture<LcUserRequestParticipantsMessageBoxComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ModalModule.forRoot()],
      declarations: [LcUserRequestParticipantsMessageBoxComponent],
      providers: [LoggerService],
      schemas: [NO_ERRORS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcUserRequestParticipantsMessageBoxComponent);
    component = fixture.componentInstance;
    component.requirementsAddedByParticipant = [new UserRequirement()];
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
