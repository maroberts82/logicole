import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvAuditCountlistInfoComponent} from './inv-audit-countlist-info.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {InvAuditApiService} from '../services/inv-audit-api.service';
import {ToastrModule} from 'ngx-toastr';
import {LoginService} from '@lc-services/*';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';

describe('InvAuditCountlistInfoComponent', () => {
  let component: InvAuditCountlistInfoComponent;
  let fixture: ComponentFixture<InvAuditCountlistInfoComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule,
        FormsModule,
        PipesModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvAuditCountlistInfoComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        InvAuditsService,
        InvAuditApiService,
        InventoryService,
        InventoryApiService,
        LoginService,
      ],
    })
      .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditCountlistInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
