import {Injectable} from '@angular/core';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {Seller} from '@lc-seller-models';
import {Observable, of} from 'rxjs';
import {SellerLocation} from '../../../fulfillment/models/seller-location.model';
import {PermissionService} from '../../../../services/permission.service';

@Injectable()
export class SellerMockService {

  public currentSeller: Seller = new Seller();
  public associatedBuyerSellerAccounts = [];

  constructor(private logger: LoggerService, private notificationService: NotificationService,
              private loginService: LoginService, private permissionService: PermissionService) {
    this.currentSeller.sellerName = 'Name';
  }

  public getSellerAccountsByUserProfileId(userProfileId: string): Array<Seller> {
    this.logger.info('load Seller Accounts by User Profile ID');
    const sellers: Array<Seller> = [];
    sellers.push(this.createDHAHQ());
    sellers.push(this.createDHAHQFM());
    return sellers;
    // return this.sellerApiService.getSellerAccountsByUserProfileId(userProfileId);
  }
  public getSellerAccount(accountId: string): Seller {
    if (accountId === '5aa7df8311703c51923a01db') {
      return this.createDHAHQ();
    } else if (accountId === '5aa7df8311703c51923a01dd') {
      return this.createDHAHQFM();
    } else {
      const seller = new Seller();
      return seller;
    }
    // return this.sellerApiService.getSellerAccount(accountId);
  }

  public searchForSellerAccount(nameMask: string, sellerTypeMask: string, organizationIdMask: string) {
    const sellers: Array<Seller> = [];
    sellers.push( this.createDHAHQ() );
    sellers.push( this.createDHAHQFM() );
    return sellers;
 }

  public getSellersForNewAccount (nameMask: string, buyerId: string) {
    const sellers: Array<Seller> = [];
    sellers.push( this.createDHAHQ() );
    sellers.push( this.createDHAHQFM() );
    return sellers;
  }

  public resetStates() {}

  public getSellerForOrganizationIdentifier(organizationId?: string): Observable<Seller> {
    return of(new Seller());
  }

  public getSellerLocationsBySellerId(id: string): Observable<SellerLocation[]> {
    return of([new SellerLocation()]);
  }

  private createDHAHQ(): Seller {
    const b: Seller = new Seller();
    b.id = '5aa7df8311703c51923a01db';
    b.sellerName = 'Darven Trading';
    b.sellerTypeRef.sellerType = 'NON-Contracted';
    b.isExternal = false;
    b.isPurchaseCardEligible = false;
    b.isSmallBusiness = false;
    b.estimatedLeadDays = 0;

    return b;
  }

  private createDHAHQFM() {
    const b: Seller = new Seller();
    b.id = '5aa7df8311703c51923a01dd';
    b.sellerName = 'Wolf Medical Supply';
    b.sellerTypeRef.sellerType = 'Contracted';
    b.isExternal = false;
    b.isPurchaseCardEligible = false;
    b.isSmallBusiness = false;
    b.estimatedLeadDays = 0;

    return b;

  }


}
