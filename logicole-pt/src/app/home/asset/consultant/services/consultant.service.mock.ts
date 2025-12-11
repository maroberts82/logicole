import {Consultant} from '../models/consultant.model';
import {SearchInput} from '../../../../models/search-input.model';
import {UserProfile} from '@lc-app-models';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {ConsultantDropdownOption} from '../models/consultant-dropdown-option.model';

export class ConsultantServiceMock {
  public consultantSearchRecords: Array<Consultant> = [];
  public displayedConsultantSearchResults: Array<Consultant> = [];
  public searchInput: SearchInput = new SearchInput();
  public selectedConsultant: Consultant = new Consultant();

  constructor() {
  }

  public setSelectedConsultant(consultant: Consultant): void {
    this.selectedConsultant = new Consultant(consultant);
  }

  public buildConsultantDropdownOptions(consultants?: UserProfile[]): ConsultantDropdownOption[] {
    const consultantProfileOptions: ConsultantDropdownOption[] = [];

    consultants.forEach((consultant: UserProfile) => {
      consultantProfileOptions.push(new ConsultantDropdownOption({
        id: consultant.id,
        email: consultant.email,
        phoneNumber: consultant.phoneNumbers[0].value,
        fullName: consultant.lastName + ', ' + consultant.firstName
      }));
    });
    return consultantProfileOptions;
  }

  public setNameAndContactFields(selectedConsultantProfile: ConsultantDropdownOption, consultant: Consultant): Consultant {
    if (selectedConsultantProfile) {
      consultant.userProfileRef.id = selectedConsultantProfile.id;
      consultant.userProfileRef.fullName = selectedConsultantProfile.fullName ? selectedConsultantProfile.fullName : '';
      consultant.email = selectedConsultantProfile.email ? selectedConsultantProfile.email : '';
      consultant.phoneNumber = selectedConsultantProfile.phoneNumber ? selectedConsultantProfile.phoneNumber : '';
    } else {
      consultant.userProfileRef = new UserProfileRef();
      consultant.email = '';
      consultant.phoneNumber = '';
    }
    return consultant;
  }
}
