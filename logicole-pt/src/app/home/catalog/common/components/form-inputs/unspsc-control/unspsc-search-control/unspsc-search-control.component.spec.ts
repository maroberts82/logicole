import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {UnspscSearchControlComponent} from './unspsc-search-control.component';
import {FormsModule, NgForm} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {TaxonomyDataServiceMock} from '../../../../../../jmlfdc-admin/abi-management/services/taxonomy-data.service.mock';
import {AbiTaxonomyApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service';
import {AbiTaxonomyApiServiceMock} from '../../../../../../jmlfdc-admin/abi-management/services/abi-taxonomy-api.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {LoggerService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {AbiUtilityApiService} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service';
import {AbiUtilityApiServiceMock} from '../../../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service.mock';
import {TaxonomyDataService} from '../../../../../../jmlfdc-admin/abi-management/services/taxonomy-data.service';
import {LoaderService} from '../../../../../../../services/loader.service';
import {CurrencyPipe} from '@angular/common';
import {LcTextInputComponent} from '@lc-common-components';

describe('UnspscSearchControlComponent', () => {
  let component: UnspscSearchControlComponent;
  let fixture: ComponentFixture<UnspscSearchControlComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot() ],
      declarations: [ UnspscSearchControlComponent,
        LcTextInputComponent],
      providers: [
        NgForm,
        LoaderService,
        UtilService,
        CurrencyPipe,
        LoggerService,
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(UnspscSearchControlComponent);
    component = fixture.componentInstance;
    component.inputId = 'test';
    component.unspscCode = '24100000';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
