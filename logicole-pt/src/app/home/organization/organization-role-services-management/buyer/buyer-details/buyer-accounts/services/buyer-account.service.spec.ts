import {inject, TestBed} from '@angular/core/testing';

import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {HttpTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {BuyerAccountService} from './buyer-account.service';
import {BuyerService} from '../../../services/buyer.service';
import {BuyerApiService} from '../../../services/buyer-api.service';
import {SellerApiService} from '../../../../../../order/seller/services/seller-api.service';
import {LoginServiceMock} from '../../../../../../../services/core/login.service.mock';
import {BuyerApiServiceMock} from '../../../services/buyer-api.service.mock';

describe('BuyerAccountService', () => {
    beforeEach(() => {
        TestBed.configureTestingModule({
            imports: [ HttpTestModule.forRoot(), ToastrModule.forRoot() ],
            providers: [BuyerAccountService, LoggerService,
                {provide: LoginService, useClass: LoginServiceMock},
                NotificationService, BuyerService,
                {provide: BuyerApiService, useClass: BuyerApiServiceMock},
                SellerApiService,
                ProfileApiService]
        });
    });

    it('should be created', inject([BuyerAccountService], (service: BuyerAccountService) => {
        expect(service).toBeTruthy();
    }));
});
