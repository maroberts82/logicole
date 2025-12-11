import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcJournalComponent} from './lc-journal.component';
import {runA11yTests} from '../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../pipes/pipes.module';
import {LcDataWrapperComponent} from '@lc-common-components';
import {LoginService} from '../../services/core';
import {LoginServiceMock} from '../../services/core/login.service.mock';
import {PermissionService} from '../../services/permission.service';
import {PermissionServiceMock} from '../../services/permission.service.mock';
import {UtilService} from '../../services/util.service';
import {UtilServiceMock} from '../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcJournalComponent', () => {
  let component: LcJournalComponent;
  let fixture: ComponentFixture<LcJournalComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot(), PipesModule.forRoot(), BrowserAnimationsModule],
      declarations: [LcJournalComponent, LcDataWrapperComponent],
      providers: [LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcJournalComponent);
    component = fixture.componentInstance;
    component.journalsId = 'test';
    component.journals = [];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
