import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PaginationModule} from 'ngx-bootstrap/pagination';

import {LoggerService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ItemDetailsComponent} from './item-details.component';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {ItemSecondaryAbiSearchService} from '../../../catalog-management/services/item-secondary-abi-search.service';
import {ItemSecondaryAbiSearchServiceMock} from '../../../catalog-management/services/item-secondary-abi-search.service.mock';
import {AbiCollectionManagerApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service';
import {AbiCollectionManagerApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service.mock';
import {AbiStagingManagementApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {AbiStagingManagementApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service.mock';
import {DropDownListsApiService} from '../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';


describe('ItemDetailsComponent', () => {
  let component: ItemDetailsComponent;
  let fixture: ComponentFixture<ItemDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot(), PaginationModule.forRoot()],
      declarations: [ItemDetailsComponent],
      providers: [
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: ItemSecondaryAbiSearchService, useClass: ItemSecondaryAbiSearchServiceMock},
        {provide: AbiCollectionManagerApiService, useClass: AbiCollectionManagerApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        SidePanelService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ItemDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
