import {Observable, of} from 'rxjs';
import {SlepRole} from '../../models/slep-role';
import {SlepUser} from '../../models/slep-user';
import {SlepPermission} from '../../models/slep-permission';
import {Metadata} from '../../../../models/metadata.model';

export class AccessControlApiMockService {

  constructor() {
  }

  public getSlepRolesConstants(): Observable<SlepRole[]> {
    const slepRoles: Array<any> = [{
      'id': '5b033eadab7f21646b0bd9dc',
      'name': 'SLEP Service/Agency Program Manager',
      'description': 'This role is the administrator of the SLEP program for their organization to include each of the Services and Federal ' +
      'Agencies. Has access to all inventory assigned to the Service/Agency. Can manage inventory, receive test status changes, sample ' +
      'requests, reports and other alerts.',
      'isServiceSelectable': true,
      'isDodaacSelectable': false,
      'isDodaacMultiSelectable': false
    }, {
      'id': '5b033dd3a46c8405dabb71fc',
      'name': 'SLEP Unit Monitor',
      'description': 'This role is given to individuals who maintain, account for, re-label, ship, and destroy materiel at the site of ' +
      'physical SLEP inventory. Has access to all inventory assigned to the unit monitor. Can manage inventory, receive test status changes, ' +
      'sample requests, reports and other alerts.',
      'isServiceSelectable': true,
      'isDodaacSelectable': true,
      'isDodaacMultiSelectable': false
    }, {
      'id': '5b033f872166030c9647f9d1',
      'name': 'SLEP DOD Program Manager',
      'description': 'The SLEP PM role has access to all SLEP screens and lot numbers.',
      'isServiceSelectable': false,
      'isDodaacSelectable': false,
      'isDodaacMultiSelectable': false
    }, {
      'id': '5b033e382166030c9647f9ce',
      'name': 'SLEP Service/Agency Representative',
      'description': 'This role is the administrator of the SLEP program within their respective Service organizations. Has access to all ' +
      'units within the organization. Can manage inventory, receive test status changes, sample requests, reports and other alerts.',
      'isServiceSelectable': true,
      'isDodaacSelectable': true,
      'isDodaacMultiSelectable': true
    }];

    return of(slepRoles);
  }

  public getUserList(): Observable<SlepUser[]> {
    const userList: Array<any> = [{
      'appUserProfile': {
        'id': '5a4cef46117fc407b0b574fa',
        'email': 'travis.l.jackson10.ctr@mail.mil',
        'lastLoginDate': 1538510994091,
        'firstName': 'TJ',
        'lastName': 'TJ',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': 'x34554',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Jackson, Travis'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b4dec72b9749a0e516ff878', 'customer': 'AIR FORCE', 'updatedBy': 'Offurum, Chioma', 'updatedDate': 1532357407893, 'isActive': false},
      'appUserProfile': {
        'id': '5b4dec72b9749a0e516ff878',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1536150413943,
        'firstName': 'Diane',
        'lastName': 'Stull2',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'TEST',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b2a865cb9749a7dd2f9ae34'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b4df257b9749a0e516ff87a',
        'customer': 'AIR FORCE',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1532102403007,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'FM2030'}, {'dodaacId': 'FM2060'}]
      },
      'appUserProfile': {
        'id': '5b4df257b9749a0e516ff87a',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1536149785941,
        'firstName': 'Diane',
        'lastName': 'Stull4',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b32866ab9749a7dd22aaf44'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b4df2f7b9749a0e516ff87b',
        'customer': 'NAVY MILITARY SEALIFT COMMAND (MSC)',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1536149666248,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'N21015'}]
      },
      'appUserProfile': {
        'id': '5b4df2f7b9749a0e516ff87b',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1536149838984,
        'firstName': 'Diane',
        'lastName': 'Stull8',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b32866ab9749a7dd22aaf44'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b50d96fb9749abb460e4be9',
        'customer': 'NAVY MILITARY SEALIFT COMMAND (MSC)',
        'updatedBy': 'Lindsey, Lynn',
        'updatedDate': 1536083041352,
        'isActive': false
      },
      'appUserProfile': {
        'id': '5b50d96fb9749abb460e4be9',
        'email': 'lynn.c.lindsey.ctr@mail.mil',
        'lastLoginDate': 1539696388662,
        'firstName': 'Lynn',
        'lastName': 'Lindsey',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-619-6758',
        'reasonForAccess': 'SLEP Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Lindsey, Lynn',
        'createdByID': '5b2a876fb9749a7dd2f9ae38'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b50da17b9749abb460e4bea', 'customer': 'COAST GUARD', 'updatedBy': 'Lindsey, Lynn', 'updatedDate': 1532096027063, 'isActive': false},
      'appUserProfile': {
        'id': '5b50da17b9749abb460e4bea',
        'email': 'lynn.c.lindsey.ctr@mail.mil',
        'lastLoginDate': 1539625202748,
        'firstName': 'Lynn',
        'lastName': 'Lindsey',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-619-6758',
        'reasonForAccess': 'SLEP Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Lindsey, Lynn',
        'createdByID': '5b2a876fb9749a7dd2f9ae38'
      }
    }, {
      'appUserProfile': {
        'id': '5b51cd0953175cb4b5d9a07a',
        'email': 'hao.t.hong.ctr@mail.mil',
        'lastLoginDate': 1539789407015,
        'firstName': 'JMAR',
        'lastName': 'SLEP',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '301-619-1993',
        'reasonForAccess': 'JMAR System Profile',
        '_metadata': new Metadata(),
        'createdBy': 'Roberts, Matt',
        'createdByID': '5b3555f0eb8f61cebea6e16b'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b51da1cb9749abb46b2da6e',
        'customer': 'AIR FORCE',
        'comment': 'test',
        'updatedBy': 'Ahmed, Raza',
        'updatedDate': 1532360180937,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'FM4484'}]
      },
      'appUserProfile': {
        'id': '5b51da1cb9749abb46b2da6e',
        'email': 'raza.ahmed.ctr@mail.mil',
        'lastLoginDate': 1537287605692,
        'firstName': 'Raza',
        'lastName': 'Ahmed',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301-619-3931',
        'reasonForAccess': 'SLEP Test',
        '_metadata': new Metadata(),
        'createdBy': 'Ahmed, Raza',
        'createdByID': '59ca50a39a50fa3fc9129770'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b52034eb9749abb46b2da70', 'customer': 'NCR-MD', 'updatedBy': 'Offurum, Chioma', 'updatedDate': 1532103283067, 'isActive': false},
      'appUserProfile': {
        'id': '5b52034eb9749abb46b2da70',
        'email': 'chioma.i.offurum.ctr@mail.mil',
        'lastLoginDate': 1532359879310,
        'firstName': 'Chioma',
        'lastName': 'Offurum',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '2014569854',
        'reasonForAccess': 'Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Offurum, Chioma',
        'createdByID': '5b50dc71b9749abb460e4bee'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b520cb2b9749abb46b2da71',
        'customer': 'CENTERS FOR DISEASE CONTROL (TB ELIMINATION)',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1536093443376,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'CDCTBE'}]
      },
      'appUserProfile': {
        'id': '5b520cb2b9749abb46b2da71',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1536150537589,
        'firstName': 'Diane',
        'lastName': 'Stull3',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Testing SLEP',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b32866ab9749a7dd22aaf44'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b523ab0b9749abb46b2da73',
        'customer': 'NAVY MILITARY SEALIFT COMMAND (MSC)',
        'comment': 'Service rep for Big Horn, Apache, Sioux, and Invincible Navy ships',
        'updatedBy': 'Lindsey, Lynn',
        'updatedDate': 1537198813235,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'N21090'}, {'dodaacId': 'N21091'}, {'dodaacId': 'N21306'}, {'dodaacId': 'N21468'}]
      },
      'appUserProfile': {
        'id': '5b523ab0b9749abb46b2da73',
        'email': 'lynn.c.lindsey.ctr@mail.mil',
        'lastLoginDate': 1539697911456,
        'firstName': 'Lynn',
        'lastName': 'Lindsey',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301-619-3962',
        'reasonForAccess': 'SLEP Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Lindsey, Lynn',
        'createdByID': '5b2a876fb9749a7dd2f9ae38'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b5763c9b9749abb463693ad', 'customer': 'NAVY (EXCLUDING MSC)', 'updatedBy': 'Lindsey, Lynn', 'updatedDate': 1536083104845, 'isActive': false},
      'appUserProfile': {
        'id': '5b5763c9b9749abb463693ad',
        'email': 'lynn.c.lindsey.ctr@mail.mil',
        'lastLoginDate': 1539693318430,
        'firstName': 'Lynn',
        'lastName': 'Lindsey',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-619-3962',
        'reasonForAccess': 'SLEP Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Lindsey, Lynn',
        'createdByID': '5b5762d3b9749abb463693ac'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b576841b9749abb463693ae',
        'customer': 'NAVY (EXCLUDING MSC)',
        'comment': 'N68095, N68096, N69098',
        'updatedBy': 'Lindsey, Lynn',
        'updatedDate': 1534337182039,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'N00162'}, {'dodaacId': 'N61463'}, {'dodaacId': 'N61564'}]
      },
      'appUserProfile': {
        'id': '5b576841b9749abb463693ae',
        'email': 'lynn.c.lindsey.ctr@mail.mil',
        'lastLoginDate': 1539010593447,
        'firstName': 'Lynn',
        'lastName': 'Lindsey',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301-619-3962',
        'reasonForAccess': 'SLEP Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Lindsey, Lynn',
        'createdByID': '5b5762d3b9749abb463693ac'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b58b12cb9749abb46a7cf02',
        'customer': 'ARMY',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1539628231565,
        'isActive': false,
        'dodaacs': [{'dodaacId': '753239'}]
      },
      'appUserProfile': {
        'id': '5b58b12cb9749abb46a7cf02',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1536149812780,
        'firstName': 'Diane',
        'lastName': 'Stull6',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b32866ab9749a7dd22aaf44'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b5b2f23b9749a089b4cb8ad',
        'customer': 'DEPARTMENT OF STATE',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1537281343621,
        'isActive': false,
        'dodaacs': [{'dodaacId': '19B5AB'}]
      },
      'appUserProfile': {
        'id': '5b5b2f23b9749a089b4cb8ad',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1537281874105,
        'firstName': 'Diane',
        'lastName': 'Stull5',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b32866ab9749a7dd22aaf44'
      }
    }, {
      'appUserProfile': {
        'id': '5b64a8a4b9749a089b53a4cf',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1536609222760,
        'firstName': 'Eletta',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '8727',
        'reasonForAccess': 'testing',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5b50d752b9749abb460e4be8'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b64aed7b9749a089b53a4d1', 'customer': 'NAVY (EXCLUDING MSC)', 'updatedBy': 'Bacy, Eletta', 'updatedDate': 1536604833161, 'isActive': false},
      'appUserProfile': {
        'id': '5b64aed7b9749a089b53a4d1',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1536604860178,
        'firstName': 'Eletta',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '8727',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5b50d752b9749abb460e4be8'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b64aeeeb9749a089b53a4d2',
        'customer': 'NAVY (EXCLUDING MSC)',
        'updatedBy': 'Bacy, Eletta',
        'updatedDate': 1536604851589,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'N00162'}, {'dodaacId': 'N00183'}, {'dodaacId': 'N00203'}, {'dodaacId': 'N00211'},
          {'dodaacId': 'N00231'}, {'dodaacId': 'N00232'}, {'dodaacId': 'N00259'}, {'dodaacId': 'N00285'}, {'dodaacId': 'N03368'},
          {'dodaacId': 'N03369'}, {'dodaacId': 'N05840'}, {'dodaacId': 'N07207'}, {'dodaacId': 'N20095'}, {'dodaacId': 'N20103'},
          {'dodaacId': 'N20126'}, {'dodaacId': 'N20127'}, {'dodaacId': 'N20130'}, {'dodaacId': 'N20131'}, {'dodaacId': 'N20134'},
          {'dodaacId': 'N20135'}, {'dodaacId': 'N20136'}, {'dodaacId': 'N20137'}, {'dodaacId': 'N20138'}, {'dodaacId': 'N20139'},
          {'dodaacId': 'N20141'}, {'dodaacId': 'N20181'}, {'dodaacId': 'N20993'}, {'dodaacId': 'N20996'}, {'dodaacId': 'N21024'},
          {'dodaacId': 'N21038'}, {'dodaacId': 'N21040'}, {'dodaacId': 'N21041'}, {'dodaacId': 'N21045'}, {'dodaacId': 'N21100'},
          {'dodaacId': 'N21101'}, {'dodaacId': 'N21102'}, {'dodaacId': 'N21218'}, {'dodaacId': 'N21247'}, {'dodaacId': 'N21297'},
          {'dodaacId': 'N21302'}, {'dodaacId': 'N21313'}, {'dodaacId': 'N21345'}, {'dodaacId': 'N21346'}, {'dodaacId': 'N21367'},
          {'dodaacId': 'N21387'}, {'dodaacId': 'N21388'}, {'dodaacId': 'N21389'}, {'dodaacId': 'N21400'}, {'dodaacId': 'N21404'},
          {'dodaacId': 'N21405'}, {'dodaacId': 'N21411'}, {'dodaacId': 'N21413'}, {'dodaacId': 'N21422'}, {'dodaacId': 'N21427'},
          {'dodaacId': 'N21428'}, {'dodaacId': 'N21429'}, {'dodaacId': 'N21447'}, {'dodaacId': 'N21449'}, {'dodaacId': 'N21450'},
          {'dodaacId': 'N21451'}, {'dodaacId': 'N21452'}, {'dodaacId': 'N21453'}, {'dodaacId': 'N21454'}, {'dodaacId': 'N21455'},
          {'dodaacId': 'N21456'}, {'dodaacId': 'N21457'}, {'dodaacId': 'N21461'}, {'dodaacId': 'N21463'}, {'dodaacId': 'N21466'},
          {'dodaacId': 'N21487'}, {'dodaacId': 'N21530'}, {'dodaacId': 'N21531'}, {'dodaacId': 'N21533'}, {'dodaacId': 'N21560'},
          {'dodaacId': 'N21639'}, {'dodaacId': 'N21640'}, {'dodaacId': 'N21656'}, {'dodaacId': 'N21657'}, {'dodaacId': 'N21660'},
          {'dodaacId': 'N21685'}, {'dodaacId': 'N21686'}, {'dodaacId': 'N21687'}, {'dodaacId': 'N21690'}, {'dodaacId': 'N21692'},
          {'dodaacId': 'N21700'}, {'dodaacId': 'N21761'}, {'dodaacId': 'N21762'}, {'dodaacId': 'N21763'}, {'dodaacId': 'N21764'},
          {'dodaacId': 'N21806'}, {'dodaacId': 'N21807'}, {'dodaacId': 'N21808'}, {'dodaacId': 'N21817'}, {'dodaacId': 'N21820'},
          {'dodaacId': 'N21821'}, {'dodaacId': 'N21822'}, {'dodaacId': 'N21825'}, {'dodaacId': 'N21826'}, {'dodaacId': 'N21827'},
          {'dodaacId': 'N21829'}, {'dodaacId': 'N21830'}, {'dodaacId': 'N21832'}, {'dodaacId': 'N21833'}, {'dodaacId': 'N21834'},
          {'dodaacId': 'N21847'}, {'dodaacId': 'N21852'}, {'dodaacId': 'N21853'}, {'dodaacId': 'N21859'}, {'dodaacId': 'N21879'},
          {'dodaacId': 'N21880'}, {'dodaacId': 'N21900'}, {'dodaacId': 'N21901'}, {'dodaacId': 'N21902'}, {'dodaacId': 'N21923'},
          {'dodaacId': 'N21925'}, {'dodaacId': 'N21926'}, {'dodaacId': 'N21927'}, {'dodaacId': 'N21928'}, {'dodaacId': 'N21929'},
          {'dodaacId': 'N21931'}, {'dodaacId': 'N21932'}, {'dodaacId': 'N21940'}, {'dodaacId': 'N21941'}, {'dodaacId': 'N21942'},
          {'dodaacId': 'N21943'}, {'dodaacId': 'N21944'}, {'dodaacId': 'N21945'}, {'dodaacId': 'N21946'}, {'dodaacId': 'N21947'},
          {'dodaacId': 'N21948'}, {'dodaacId': 'N21949'}, {'dodaacId': 'N21950'}, {'dodaacId': 'N21951'}, {'dodaacId': 'N21952'},
          {'dodaacId': 'N21953'}, {'dodaacId': 'N21954'}, {'dodaacId': 'N21955'}, {'dodaacId': 'N21956'}, {'dodaacId': 'N21958'},
          {'dodaacId': 'N21959'}, {'dodaacId': 'N22143'}, {'dodaacId': 'N22144'}, {'dodaacId': 'N22145'}, {'dodaacId': 'N22146'},
          {'dodaacId': 'N22147'}, {'dodaacId': 'N22178'}, {'dodaacId': 'N22202'}, {'dodaacId': 'N22992'}, {'dodaacId': 'N22993'},
          {'dodaacId': 'N22994'}, {'dodaacId': 'N22995'}, {'dodaacId': 'N22996'}, {'dodaacId': 'N22997'}, {'dodaacId': 'N22999'},
          {'dodaacId': 'N23013'}, {'dodaacId': 'N23027'}, {'dodaacId': 'N23028'}, {'dodaacId': 'N23145'}, {'dodaacId': 'N23146'},
          {'dodaacId': 'N23147'}, {'dodaacId': 'N23148'}, {'dodaacId': 'N23149'}, {'dodaacId': 'N23150'}, {'dodaacId': 'N23151'},
          {'dodaacId': 'N23152'}, {'dodaacId': 'N23153'}, {'dodaacId': 'N23154'}, {'dodaacId': 'N23155'}, {'dodaacId': 'N23156'},
          {'dodaacId': 'N23159'}, {'dodaacId': 'N23160'}, {'dodaacId': 'N23161'}, {'dodaacId': 'N23162'}, {'dodaacId': 'N23163'},
          {'dodaacId': 'N23164'}, {'dodaacId': 'N23165'}, {'dodaacId': 'N23166'}, {'dodaacId': 'N23168'}, {'dodaacId': 'N23170'},
          {'dodaacId': 'N23171'}, {'dodaacId': 'N23172'}, {'dodaacId': 'N23173'}, {'dodaacId': 'N23180'}, {'dodaacId': 'N23181'},
          {'dodaacId': 'N23182'}, {'dodaacId': 'N23183'}, {'dodaacId': 'N23190'}, {'dodaacId': 'N23424'}, {'dodaacId': 'N3012A'},
          {'dodaacId': 'N3013A'}, {'dodaacId': 'N3014A'}, {'dodaacId': 'N3015A'}, {'dodaacId': 'N30215'}, {'dodaacId': 'N30702'},
          {'dodaacId': 'N32185'}, {'dodaacId': 'N32253'}, {'dodaacId': 'N32421'}, {'dodaacId': 'N32547'}, {'dodaacId': 'N32553'},
          {'dodaacId': 'N32575'}, {'dodaacId': 'N32643'}, {'dodaacId': 'N32645'}, {'dodaacId': 'N3277A'}, {'dodaacId': 'N3368B'},
          {'dodaacId': 'N35274'}, {'dodaacId': 'N35275'}, {'dodaacId': 'N35276'}, {'dodaacId': 'N35949'}, {'dodaacId': 'N38012'},
          {'dodaacId': 'N39163'}, {'dodaacId': 'N39174'}, {'dodaacId': 'N3955A'}, {'dodaacId': 'N39587'}, {'dodaacId': 'N40623'},
          {'dodaacId': 'N4068A'}, {'dodaacId': 'N41425'}, {'dodaacId': 'N41675'}, {'dodaacId': 'N41718'}, {'dodaacId': 'N41991'},
          {'dodaacId': 'N42221'}, {'dodaacId': 'N42256'}, {'dodaacId': 'N42270'}, {'dodaacId': 'N4321A'}, {'dodaacId': 'N4365A'},
          {'dodaacId': 'N45020'}, {'dodaacId': 'N45235'}, {'dodaacId': 'N45237'}, {'dodaacId': 'N4608A'}, {'dodaacId': 'N47198'},
          {'dodaacId': 'N47430'}, {'dodaacId': 'N48462'}, {'dodaacId': 'N48488'}, {'dodaacId': 'N49338'}, {'dodaacId': 'N50190'},
          {'dodaacId': 'N50460'}, {'dodaacId': 'N50462'}, {'dodaacId': 'N53211'}, {'dodaacId': 'N53257'}, {'dodaacId': 'N53831'},
          {'dodaacId': 'N54090'}, {'dodaacId': 'N55105'}, {'dodaacId': 'N55568'}, {'dodaacId': 'N55684'}, {'dodaacId': 'N55685'},
          {'dodaacId': 'N55686'}, {'dodaacId': 'N55687'}, {'dodaacId': 'N55688'}, {'dodaacId': 'N57007'}, {'dodaacId': 'N57020'},
          {'dodaacId': 'N57100'}, {'dodaacId': 'N61337'}, {'dodaacId': 'N61463'}, {'dodaacId': 'N61564'}, {'dodaacId': 'N61726'},
          {'dodaacId': 'N66094'}, {'dodaacId': 'N66095'}, {'dodaacId': 'N66096'}, {'dodaacId': 'N66097'}, {'dodaacId': 'N66098'},
          {'dodaacId': 'N66099'}, {'dodaacId': 'N66101'}, {'dodaacId': 'N68084'}, {'dodaacId': 'N68093'}, {'dodaacId': 'N68094'},
          {'dodaacId': 'N68095'}, {'dodaacId': 'N68096'}, {'dodaacId': 'N68098'}, {'dodaacId': 'N68292'}, {'dodaacId': 'N68470'},
          {'dodaacId': 'N68610'}, {'dodaacId': 'N69402'}, {'dodaacId': 'N69407'}, {'dodaacId': 'N81464'}, {'dodaacId': 'N82630'},
          {'dodaacId': 'R39872'}, {'dodaacId': 'V44392'}, {'dodaacId': 'V52738'}]
      },
      'appUserProfile': {
        'id': '5b64aeeeb9749a089b53a4d2',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1536604959736,
        'firstName': 'Eletta',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '8727',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5b50d752b9749abb460e4be8'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b64af14b9749a089b53a4d3',
        'customer': 'NAVY (EXCLUDING MSC)',
        'updatedBy': 'Bacy, Eletta',
        'updatedDate': 1534187846332,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'N32575'}]
      },
      'appUserProfile': {
        'id': '5b64af14b9749a089b53a4d3',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1539877214704,
        'firstName': 'Eletta',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '8727',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5b50d752b9749abb460e4be8'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b72c8e0b9749a089b53a4dd',
        'customer': 'FEDERAL BUREAU OF PRISONS',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1536093558159,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'BOPNCR'}]
      },
      'appUserProfile': {
        'id': '5b72c8e0b9749a089b53a4dd',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1536150465253,
        'firstName': 'Diane',
        'lastName': 'Stull7',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Test',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b4dd369b9749a0e51e969f0'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b8ec502b9749acbebdf18a0',
        'customer': 'NAVY MILITARY SEALIFT COMMAND (MSC)',
        'updatedBy': 'Lindsey, Lynn',
        'updatedDate': 1536083377191,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'N21306'}]
      },
      'appUserProfile': {
        'id': '5b8ec502b9749acbebdf18a0',
        'email': 'lynn.c.lindsey.ctr@mail.mil',
        'lastLoginDate': 1539632346819,
        'firstName': 'Lynn',
        'lastName': 'Lindsey',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301-619-3962',
        'reasonForAccess': 'SLEP Testing',
        '_metadata': new Metadata(),
        'createdBy': 'Lindsey, Lynn',
        'createdByID': '5b72cc3bb9749a089b53a4de'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b9a5789b9749acbd996bdf2',
        'comment': 'Added by automation Added by automation Added by automation Added by automation Added by automation Added by automation',
        'updatedBy': 'Stull, Diane',
        'updatedDate': 1538741238283,
        'isActive': false
      },
      'appUserProfile': {
        'id': '5b9a5789b9749acbd996bdf2',
        'email': 'diane.m.stull.ctr@mail.mil',
        'lastLoginDate': 1538404973393,
        'firstName': 'Tester',
        'lastName': 'A_Automated',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301.555.1212',
        'reasonForAccess': 'Automated testing1',
        '_metadata': new Metadata(),
        'createdBy': 'Stull, Diane',
        'createdByID': '5b72c7cfb9749a089b53a4dc'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '59d7a8b49486454134887d03', 'customer': 'AIR FORCE', 'updatedBy': 'Bacy, Eletta', 'updatedDate': 1536609945842, 'isActive': false},
      'appUserProfile': {
        'id': '59d7a8b49486454134887d03',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1537541299806,
        'firstName': 'Eletta',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '8727',
        'reasonForAccess': 'testing',
        '_metadata': new Metadata(),
        'createdBy': 'LogiCole'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5a9e9400117fc46e340da60b',
        'customer': 'AIR FORCE',
        'updatedBy': 'Bacy, Eletta',
        'updatedDate': 1536609918785,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'FM2020'}, {'dodaacId': 'FM2030'}, {'dodaacId': 'FM2060'}, {'dodaacId': 'FM2300'},
          {'dodaacId': 'FM2500'}, {'dodaacId': 'FM2504'}, {'dodaacId': 'FM2520'}, {'dodaacId': 'FM2805'}, {'dodaacId': 'FM2816'},
          {'dodaacId': 'FM2823'}, {'dodaacId': 'FM2835'}, {'dodaacId': 'FM3010'}, {'dodaacId': 'FM3020'}, {'dodaacId': 'FM3022'},
          {'dodaacId': 'FM3029'}, {'dodaacId': 'FM3030'}, {'dodaacId': 'FM3047'}, {'dodaacId': 'FM3089'}, {'dodaacId': 'FM3099'},
          {'dodaacId': 'FM3300'}, {'dodaacId': 'FM4407'}, {'dodaacId': 'FM4417'}, {'dodaacId': 'FM4418'}, {'dodaacId': 'FM4419'},
          {'dodaacId': 'FM4425'}, {'dodaacId': 'FM4427'}, {'dodaacId': 'FM4460'}, {'dodaacId': 'FM4469'}, {'dodaacId': 'FM4484'},
          {'dodaacId': 'FM4497'}, {'dodaacId': 'FM4528'}, {'dodaacId': 'FM4600'}, {'dodaacId': 'FM4608'}, {'dodaacId': 'FM4610'},
          {'dodaacId': 'FM4613'}, {'dodaacId': 'FM4620'}, {'dodaacId': 'FM4621'}, {'dodaacId': 'FM4625'}, {'dodaacId': 'FM4626'},
          {'dodaacId': 'FM4659'}, {'dodaacId': 'FM4661'}, {'dodaacId': 'FM4668'}, {'dodaacId': 'FM4686'}, {'dodaacId': 'FM4690'},
          {'dodaacId': 'FM4800'}, {'dodaacId': 'FM4801'}, {'dodaacId': 'FM4803'}, {'dodaacId': 'FM4809'}, {'dodaacId': 'FM4814'},
          {'dodaacId': 'FM4819'}, {'dodaacId': 'FM4830'}, {'dodaacId': 'FM4852'}, {'dodaacId': 'FM4855'}, {'dodaacId': 'FM4856'},
          {'dodaacId': 'FM4877'}, {'dodaacId': 'FM4887'}, {'dodaacId': 'FM4897'}, {'dodaacId': 'FM5000'}, {'dodaacId': 'FM5004'},
          {'dodaacId': 'FM5202'}, {'dodaacId': 'FM5205'}, {'dodaacId': 'FM5240'}, {'dodaacId': 'FM5260'}, {'dodaacId': 'FM5270'},
          {'dodaacId': 'FM5280'}, {'dodaacId': 'FM5284'}, {'dodaacId': 'FM5288'}, {'dodaacId': 'FM5294'}, {'dodaacId': 'FM5587'},
          {'dodaacId': 'FM5606'}, {'dodaacId': 'FM5612'}, {'dodaacId': 'FM5655'}, {'dodaacId': 'FM5682'}, {'dodaacId': 'FM6152'},
          {'dodaacId': 'FM6382'}, {'dodaacId': 'FM6471'}, {'dodaacId': 'FM6615'}, {'dodaacId': 'FM6902'}, {'dodaacId': 'FM6912'},
          {'dodaacId': 'FM6913'}, {'dodaacId': 'FM6924'}, {'dodaacId': 'FM7000'}, {'dodaacId': 'FM7054'}, {'dodaacId': 'FM7080'},
          {'dodaacId': 'FM9133'}, {'dodaacId': 'FM9911'}, {'dodaacId': 'FM9912'}]
      },
      'appUserProfile': {
        'id': '5a9e9400117fc46e340da60b',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1537541317052,
        'firstName': 'Eletta af',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '8727',
        'reasonForAccess': 'Test Creation date',
        '_metadata': new Metadata()
      }
    }, {
      'appUserProfile': {
        'id': '5b11a090b9749a8ec4b82d25',
        'email': 'matthew.s.roberts36.ctr@mail.mil',
        'lastLoginDate': 1538750039465,
        'firstName': 'Matt',
        'lastName': 'Roberts',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '111',
        'reasonForAccess': 'Test',
        '_metadata': new Metadata()
      }
    }, {
      'appUserProfile': {
        'id': '5b4e1720b9749a0e516ff87e',
        'email': 'katherine.j.ward4.ctr@mail.mil',
        'lastLoginDate': 1539877771973,
        'firstName': 'Katie',
        'lastName': 'Ward',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '9762',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Ward, Katie',
        'createdByID': '59d792049486454134887cfa'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b50861eb9749a0e51d25279', 'customer': 'ARMY', 'updatedBy': 'Alexander, Sarah', 'updatedDate': 1532953824483, 'isActive': false},
      'appUserProfile': {
        'id': '5b50861eb9749a0e51d25279',
        'email': 'sarah.e.alexander39.ctr@mail.mil',
        'lastLoginDate': 1534252806578,
        'firstName': 'Sarah',
        'lastName': 'Alexander',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-619-6962',
        'reasonForAccess': 'Development',
        '_metadata': new Metadata(),
        'createdBy': 'Alexander, Sarah',
        'createdByID': '5b3241c6b9749a7dd22aaf43'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b508646b9749a0e51d2527a',
        'updatedBy': 'Alexander, Sarah',
        'updatedDate': 1532953886759,
        'isActive': false
      },
      'appUserProfile': {
        'id': '5b508646b9749a0e51d2527a',
        'email': 'sarah.e.alexander39.ctr@mail.mil',
        'lastLoginDate': 1534252742291,
        'firstName': 'Sarah',
        'lastName': 'Alexander',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301-619-6962',
        'reasonForAccess': 'Development',
        '_metadata': new Metadata(),
        'createdBy': 'Alexander, Sarah',
        'createdByID': '5b3241c6b9749a7dd22aaf43'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b508665b9749a0e51d2527b',
        'customer': 'ARMY',
        'updatedBy': 'Alexander, Sarah',
        'updatedDate': 1532697874043,
        'isActive': false,
        'dodaacs': [{'dodaacId': '753239'}]
      },
      'appUserProfile': {
        'id': '5b508665b9749a0e51d2527b',
        'email': 'sarah.e.alexander39.ctr@mail.mil',
        'lastLoginDate': 1538485000298,
        'firstName': 'Sarah',
        'lastName': 'Alexander',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301-619-6962',
        'reasonForAccess': 'Development',
        '_metadata': new Metadata(),
        'createdBy': 'Alexander, Sarah',
        'createdByID': '5b3241c6b9749a7dd22aaf43'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b50d752b9749abb460e4be8', 'customer': 'ARMY', 'updatedBy': 'Stull, Diane', 'updatedDate': 1536670863910, 'isActive': false},
      'appUserProfile': {
        'id': '5b50d752b9749abb460e4be8',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1539877237518,
        'firstName': 'Eletta army',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '8727',
        'reasonForAccess': 'testing',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5aec5df5b9749a3f5ec45c14'
      }
    }, {
      'appUserProfile': {
        'id': '5b50dea4b9749abb460e4bf3',
        'email': 'chioma.i.offurum.ctr@mail.mil',
        'lastLoginDate': 1532954044214,
        'firstName': 'Chioma',
        'lastName': 'Offurum',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-61521',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Offurum, Chioma',
        'createdByID': '5b043fcab9749a3f5eb9e3be'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b50dee0b9749abb460e4bf4',
        'customer': 'AIR FORCE',
        'updatedBy': 'Anan SLEP DOD Program Manager, Rasel',
        'updatedDate': 1532586230756,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'FM2020'}]
      },
      'appUserProfile': {
        'id': '5b50dee0b9749abb460e4bf4',
        'email': 'chioma.i.offurum.ctr@mail.mil',
        'lastLoginDate': 1538044111103,
        'firstName': 'Chioma',
        'lastName': 'Offurum',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301-61521',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Offurum, Chioma',
        'createdByID': '5b043fcab9749a3f5eb9e3be'
      }
    }, {
      'appUserProfile': {
        'id': '5b5785c8b9749abb463693af',
        'email': 'irshad.a.haq.ctr@mail.mil',
        'lastLoginDate': 1538487150577,
        'firstName': 'Irshad',
        'lastName': 'Haq',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '301-619-7978',
        'reasonForAccess': 'SLEP access',
        '_metadata': new Metadata(),
        'createdBy': 'Haq, Irshad',
        'createdByID': '5b2bb324b9749a7dd2dbdca8'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b595c61b9749abb46fd79e6',
        'customer': 'ARMY',
        'updatedBy': 'Anan SLEP DOD Program Manager, Rasel',
        'updatedDate': 1533651332448,
        'isActive': false,
        'dodaacs': [{'dodaacId': '753239'}]
      },
      'appUserProfile': {
        'id': '5b595c61b9749abb46fd79e6',
        'email': 'rasel.anan.ctr@mail.mil',
        'lastLoginDate': 1539792205189,
        'firstName': 'Rasel',
        'lastName': 'Anan SLEP Service Agency Representative',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301-61521',
        'reasonForAccess': 'SLEP',
        '_metadata': new Metadata(),
        'createdBy': 'Anan, Rasel',
        'createdByID': '5ae1d923b9749a08f6dd8766'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b595ce8b9749abb46fd79e7',
        'customer': 'ARMY',
        'updatedBy': 'Anan SLEP DOD Program Manager, Rasel',
        'updatedDate': 1538623812102,
        'isActive': false
      },
      'appUserProfile': {
        'id': '5b595ce8b9749abb46fd79e7',
        'email': 'rasel.anan.ctr@mail.mil',
        'lastLoginDate': 1539792189757,
        'firstName': 'Rasel',
        'lastName': 'Anan SLEP Service Agency Program Manager',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-61521',
        'reasonForAccess': 'SLEP',
        '_metadata': new Metadata(),
        'createdBy': 'Anan, Rasel',
        'createdByID': '5ae1d923b9749a08f6dd8766'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b595d24b9749abb46fd79e8',
        'customer': 'ARMY',
        'comment': 'This role is the administrator of the SLEP program for their organization to include each of the Services and ' +
        'Federal Agencies. Has access to all inventory assigned to the Service/Agency. Can manage i',
        'updatedBy': 'Anan SLEP DOD Program Manager, Rasel',
        'updatedDate': 1533821735848,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'W23L16'}]
      },
      'appUserProfile': {
        'id': '5b595d24b9749abb46fd79e8',
        'email': 'rasel.anan.ctr@mail.mil',
        'lastLoginDate': 1539792220426,
        'firstName': 'Anan',
        'lastName': 'Rasel Unit Monitor Daily',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301619',
        'reasonForAccess': 'SLEP Unit Monitor',
        '_metadata': new Metadata(),
        'createdBy': 'Anan, Rasel',
        'createdByID': '5ae1d923b9749a08f6dd8766'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b6dfb94b9749a089b53a4d7',
        'customer': 'DOS',
        'updatedBy': 'Carter, Jeffrey',
        'updatedDate': 1533934641242,
        'isActive': false,
        'dodaacs': [{'dodaacId': '19PQ03'}]
      },
      'appUserProfile': {
        'id': '5b6dfb94b9749a089b53a4d7',
        'email': 'tyler.j.martin60.ctr@mail.mil',
        'lastLoginDate': 1539776461652,
        'firstName': 'Tyler',
        'lastName': 'Martin',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '3016196969',
        'reasonForAccess': 'SLEP DEV',
        '_metadata': new Metadata(),
        'createdBy': 'Carter, Jeffrey',
        'createdByID': '5b3ba479b9749a7dd2f3ccf3'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5b71c203b9749a089b53a4d8', 'customer': 'MARINE CORPS', 'updatedBy': 'Younkins, Curtis', 'updatedDate': 1534182205303, 'isActive': false},
      'appUserProfile': {
        'id': '5b71c203b9749a089b53a4d8',
        'email': 'curtis.d.younkins.ctr@mail.mil',
        'lastLoginDate': 1539878503312,
        'firstName': 'Curtis',
        'lastName': 'YounkinsB',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '301-619-8734',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Younkins, Curtis',
        'createdByID': '5a9022d03cc5fd0840c66832'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b71c25bb9749a089b53a4d9',
        'customer': 'MARINE CORPS',
        'updatedBy': 'Younkins, Curtis',
        'updatedDate': 1534182249498,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'M08321'}]
      },
      'appUserProfile': {
        'id': '5b71c25bb9749a089b53a4d9',
        'email': 'curtis.d.younkins.ctr@mail.mil',
        'lastLoginDate': 1539876723690,
        'firstName': 'Curtis',
        'lastName': 'YounkinsC',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '301-619-8734',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Younkins, Curtis',
        'createdByID': '5a9022d03cc5fd0840c66832'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5b71c295b9749a089b53a4da',
        'customer': 'MARINE CORPS',
        'updatedBy': 'Younkins, Curtis',
        'updatedDate': 1534182273045,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'M08321'}]
      },
      'appUserProfile': {
        'id': '5b71c295b9749a089b53a4da',
        'email': 'curtis.d.younkins.ctr@mail.mil',
        'lastLoginDate': 1539877159240,
        'firstName': 'Curtis',
        'lastName': 'YounkinsD',
        'slepRoleName': 'SLEP Unit Monitor',
        'slepRoleId': '5b033dd3a46c8405dabb71fc',
        'phoneNumber': '301-619-8734',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Younkins, Curtis',
        'createdByID': '5a9022d03cc5fd0840c66832'
      }
    }, {
      'appUserProfile': {
        'id': '5b914792b9749acbd9c000c7',
        'email': 'hannan.m.chowdhury.ctr@mail.mil',
        'lastLoginDate': 1537473187056,
        'firstName': 'Hannan',
        'lastName': 'Chowdhury',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '8737',
        'reasonForAccess': 'testSlepAgency role',
        '_metadata': new Metadata(),
        'createdBy': 'Chowdhury, Hannan',
        'createdByID': '5b901b53b9749acbd90880e5'
      }
    }, {
      'slepUserProfile': {'appUserProfileRefId': '5ba52e4bb9749a086871e1de', 'customer': 'MARINE CORPS', 'updatedBy': 'Bacy, Eletta', 'updatedDate': 1537555054527, 'isActive': false},
      'appUserProfile': {
        'id': '5ba52e4bb9749a086871e1de',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1537555216215,
        'firstName': 'Eletta mc',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Program Manager',
        'slepRoleId': '5b033eadab7f21646b0bd9dc',
        'phoneNumber': '8727',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5aba4ba5122ff8089aba4f73'
      }
    }, {
      'slepUserProfile': {
        'appUserProfileRefId': '5ba52ebcb9749a086871e1df',
        'customer': 'MARINE CORPS',
        'updatedBy': 'Bacy, Eletta mc',
        'updatedDate': 1537555351240,
        'isActive': false,
        'dodaacs': [{'dodaacId': 'M27120'}]
      },
      'appUserProfile': {
        'id': '5ba52ebcb9749a086871e1df',
        'email': 'eletta.l.bacy.ctr@mail.mil',
        'lastLoginDate': 1539877222102,
        'firstName': 'Eletta mc',
        'lastName': 'Bacy',
        'slepRoleName': 'SLEP Service/Agency Representative',
        'slepRoleId': '5b033e382166030c9647f9ce',
        'phoneNumber': '8727',
        'reasonForAccess': 'test',
        '_metadata': new Metadata(),
        'createdBy': 'Bacy, Eletta',
        'createdByID': '5aba4ba5122ff8089aba4f73'
      }
    }, {
      'appUserProfile': {
        'id': '5ba8f0cbb9749a0868f70abc',
        'email': 'ivan.r.domenech.ctr@mail.mil',
        'lastLoginDate': 1537802937582,
        'firstName': 'Ivan',
        'lastName': 'Domenech',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '7310',
        'reasonForAccess': 'Work',
        '_metadata': new Metadata(),
        'createdBy': 'Roberts, Matt',
        'createdByID': '59383f8121660323a96ee6b8'
      }
    }, {
      'appUserProfile': {
        'id': '5baa4cf3b9749a08686b4fae',
        'email': 'thomas.htwe.ctr@mail.mil',
        'lastLoginDate': 1539091595384,
        'firstName': 'Thomas',
        'lastName': 'Htwe',
        'slepRoleName': 'SLEP DOD Program Manager',
        'slepRoleId': '5b033f872166030c9647f9d1',
        'phoneNumber': '3292',
        'reasonForAccess': 'test agency access manager',
        '_metadata': new Metadata(),
        'createdBy': 'Htwe, Thomas',
        'createdByID': '5ba10db0b9749af1b1e59ed1'
      }
    }];


    return of(userList);
  }

  public updateUser(selectedUser: any, selectedPermissions: SlepPermission): Observable<any> {
    return of(0);
  }
}
