import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';

@Injectable()
export class UpdateSellerInOffersApiService extends ApiService{

    constructor(logger: LoggerService,
                http: HttpClient,
                authenticationService: AuthenticationService,
                protected loaderService: LoaderService) {
        super(ApiConstants.SELLER_API, logger, http, authenticationService, loaderService);
    }

    public getSellerList() {
        return this.get('getSellerList');
    }

    public updateSellersAndOffers(changeToSellerName: string, sellerNamesToUpdate: Array<string>) {
        return this.post('updateSellersAndOffers?changeToSellerName=' + changeToSellerName, sellerNamesToUpdate);
    }
}
