import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {InvAuditProgressDetailsComponent} from './inv-audit-progress-details.component';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../pipes/pipes.module';
import {InvAuditsService} from '../services/inv-audits.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule} from 'ngx-toastr';
import {FormsModule} from '@angular/forms';
import {CatalogSearchService} from '../../../order/catalog/catalog-search/services/catalog-search.service';
import {CatalogSearchApiService} from '../../../order/catalog/catalog-search/services/catalog-search-api.service';
import {CatalogSearchProductApiService} from '../../../order/catalog/catalog-search/services/catalog-search-product-api.service';
import {CartService} from '../../../order/cart/services/cart.service';
import {CartApiService} from '../../../order/cart/services/cart-api.service';
import {ViewOrderApiService} from '../../../order/view-orders/services/view-order-api.service';
import {WishlistApiService} from '../../../order/lists/services/wishlist-api.service';
import {InvAuditApiService} from '../services/inv-audit-api.service';


describe('InvAuditProgressDetailsComponent', () => {
  let component: InvAuditProgressDetailsComponent;
  let fixture: ComponentFixture<InvAuditProgressDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [InvAuditProgressDetailsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        SidePanelService,
        InvAuditsService,
        InvAuditApiService,
        CatalogSearchService,
        CatalogSearchApiService,
        CatalogSearchProductApiService,
        CartService,
        CartApiService,
        ViewOrderApiService,
        WishlistApiService,
      ],
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvAuditProgressDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
