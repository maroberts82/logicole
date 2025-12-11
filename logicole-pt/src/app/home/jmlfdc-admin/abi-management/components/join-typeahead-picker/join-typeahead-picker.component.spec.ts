import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinTypeaheadPickerComponent} from './join-typeahead-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTypeaheadComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiTypeaheadApiService} from '../../services/abi-typeahead-api.service';
import {AbiTypeaheadServiceMock} from '../../services/abi-typeahead.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinTypeaheadPickerComponent', () => {
  let component: JoinTypeaheadPickerComponent;
  let fixture: ComponentFixture<JoinTypeaheadPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule
      ],
      declarations: [
        JoinTypeaheadPickerComponent,
        LcTypeaheadComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService,
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinTypeaheadPickerComponent);
    component = fixture.componentInstance;
    component.tapId = 'test';
    component.tapLabel = 'test';
    component.tapDestinationModel = {recordIdentifier: 'A', test: 'one'};
    component.tapPropertyName = 'test';
    component.tapSourceModelList = [{recordIdentifier: 'A', test: 'one'}, {recordIdentifier: 'B', test: 'two'}];
    component.typeaheadList = ['one', 'two'];
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
