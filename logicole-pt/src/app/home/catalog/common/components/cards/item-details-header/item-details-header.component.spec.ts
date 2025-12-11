import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ItemDetailsHeaderComponent} from './item-details-header.component';
import {LoggerService} from '@lc-logger-service';
import {ItemService} from '../../../../item-management/services/item.service';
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
import {Item} from '../../../../models/item.model';

describe('ItemDetailsHeaderComponent', () => {
  let component: ItemDetailsHeaderComponent;
  let fixture: ComponentFixture<ItemDetailsHeaderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot() ],
      declarations: [ ItemDetailsHeaderComponent,
        LcElementCheckerDirective
      ],
      providers: [
        ItemService,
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
    fixture = TestBed.createComponent(ItemDetailsHeaderComponent);
    component = fixture.componentInstance;
    component.item = new Item();
    component.inputId = 'test';
    component.isReadOnly = false;

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
