import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {ChooseProfileComponent} from './choose-profile.component';
import {NavigationTestModule} from '@lc-test-modules';
import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {WindowService} from '../../../services/window.service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ChooseProfileComponent', () => {
  let component: ChooseProfileComponent;
  let fixture: ComponentFixture<ChooseProfileComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule, ToastrModule.forRoot(), NavigationTestModule.forRoot(), CommonComponentsModule.forRoot(), BrowserAnimationsModule],
      declarations: [ChooseProfileComponent],
      providers: [
        LoggerService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        NotificationService,
        WindowService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChooseProfileComponent);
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
        loggerService.error(`${error}`);
      });
  }));

});
