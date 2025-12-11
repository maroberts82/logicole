import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewBusinessContactSkillComponent} from './new-business-contact-skill.component';
import {BusinessContactSkillComponent} from '../business-contact-skill/business-contact-skill.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {BusinessContactsServiceMock} from '../../services/business-contacts.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../home-components/my-profile.component.spec';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';

describe('NewBusinessContactSkillComponent', () => {
  let component: BusinessContactSkillComponent;
  let fixture: ComponentFixture<BusinessContactSkillComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        FormsModule,
        DirectivesModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        BusinessContactSkillComponent
      ],
      providers: [
        LoggerService,
        {provide: BusinessContactsService, useClass: BusinessContactsServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessContactSkillComponent);
    component = fixture.componentInstance;
    component.skill = 'TEST';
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
  }));
});
