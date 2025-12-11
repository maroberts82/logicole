import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ServerConfigurationsComponent} from './server-configurations.component';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {HttpTestModule} from '@lc-test-modules';
import {AuthenticationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

describe('ServerConfigurationsComponent', () => {
  let component: ServerConfigurationsComponent;
  let fixture: ComponentFixture<ServerConfigurationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        HttpTestModule,
        BrowserAnimationsModule
      ],
      declarations: [
        ServerConfigurationsComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, ArraySortPipePipe, LoaderService, StringArrayCaseInsensitiveSortPipe,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ServerConfigurationsComponent);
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
