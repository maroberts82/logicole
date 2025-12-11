import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EnterpriseSourcingSearchComponent} from './enterprise-sourcing-search.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {EnterpriseSourcingService} from './services/enterprise-sourcing.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';
import {SidePanelService} from '../../../services/side-panel.service';

describe('EnterpriseSourcingSearchComponent', () => {
  let component: EnterpriseSourcingSearchComponent;
  let fixture: ComponentFixture<EnterpriseSourcingSearchComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot() ],
      declarations: [ EnterpriseSourcingSearchComponent ],
      providers: [
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        SidePanelService,
        EnterpriseSourcingService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EnterpriseSourcingSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
