import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PackagingDetailsComponent} from './packaging-details.component';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {AbiUtilityApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {AbiUtilityApiServiceMock} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service.mock';
import {Item} from '../../../../../models/item.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CurrencyPipe} from '@angular/common';
import {ItemService} from '../../../../../item-management/services/item.service';
import {ItemServiceMock} from '../../../../../item-management/services/item.service.mock';

describe('PackagingDetailsComponent', () => {
  let component: PackagingDetailsComponent;
  let fixture: ComponentFixture<PackagingDetailsComponent>;
  let logger: LoggerService;

  function getElementById(id){
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        PackagingDetailsComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        { provide: UtilService, useClass: UtilServiceMock },
        { provide: ItemService, useClass: ItemServiceMock },
        { provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock },
        PackagingLabelsService,
        CurrencyPipe,

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackagingDetailsComponent);
    component = fixture.componentInstance;
    component.item = new Item();
    component.isReadOnly = false;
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
