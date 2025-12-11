import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {LcNotesComponent} from './lc-notes.component';
import {FormsModule} from '@angular/forms';
import {LoggerService, LoginService} from '@lc-services/*';
import {LcDataWrapperComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginServiceMock} from '../../services/core/login.service.mock';
import {PipesModule} from '../../pipes/pipes.module';
import {PermissionService} from '../../services/permission.service';
import {PermissionServiceMock} from '../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcNotesComponent', () => {
  let component: LcNotesComponent;
  let fixture: ComponentFixture<LcNotesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot(), PipesModule.forRoot(), BrowserAnimationsModule],
      declarations: [LcNotesComponent, LcDataWrapperComponent],
      providers: [LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcNotesComponent);
    component = fixture.componentInstance;
    component.notesId = 'test';
    component.notes = [];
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
