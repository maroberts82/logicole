import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcBusinessContactFinderComponent} from './lc-business-contact-finder.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcContactSelectedDirective} from './lc-contact-selected.directive';
import {BusinessContactsApiService} from '../../home/utilities/business-contacts/services/business-contacts-api-service';
import {BusinessContactsServiceMock} from '../../home/utilities/business-contacts/services/business-contacts.service.mock';
import {BusinessContactsApiServiceMock} from '../../home/utilities/business-contacts/services/business-contacts-api-service.mock';
import {BusinessContactsService} from '../../home/utilities/business-contacts/services/business-contacts.service';

describe('LcBusinessContactFinderComponent', () => {
  let component: LcBusinessContactFinderComponent;
  let fixture: ComponentFixture<LcBusinessContactFinderComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        LcBusinessContactFinderComponent,
        LcContactSelectedDirective
      ],
      providers: [
        LoggerService,
        {provide: BusinessContactsService, useClass: BusinessContactsServiceMock},
        {provide: BusinessContactsApiService, useClass: BusinessContactsApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcBusinessContactFinderComponent);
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
        logger.error(`${error}`);
      });
  }));
});
