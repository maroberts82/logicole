import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {ItemSecondaryAbiSearchService} from '../../../../catalog-management/services/item-secondary-abi-search.service';
import {ItemSecondaryAbiSearchServiceMock} from '../../../../catalog-management/services/item-secondary-abi-search.service.mock';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {DomSanitizer} from '@angular/platform-browser';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {FileManagerServiceMock} from '../../../../../../services/file-manager.service.mock';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';
import {CatalogDetailsHeaderComponent} from './catalog-details-header.component';
import {Catalog} from '../../../../models/catalog.model';
import {CatalogItem} from '../../../../models/catalog-item.model';

describe('CatalogDetailsHeaderComponent', () => {
  let component: CatalogDetailsHeaderComponent;
  let fixture: ComponentFixture<CatalogDetailsHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot() ],
      declarations: [ CatalogDetailsHeaderComponent,
        LcElementCheckerDirective
      ],
      providers: [
        CatalogService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: ItemSecondaryAbiSearchService, useClass: ItemSecondaryAbiSearchServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        LoggerService,
        DomSanitizer
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogDetailsHeaderComponent);
    component = fixture.componentInstance;
    component.catalogItemRecord = new CatalogItem();
    component.isReadOnly = false;

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
