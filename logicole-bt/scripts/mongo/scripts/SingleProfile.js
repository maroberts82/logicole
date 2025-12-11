/*\
- Single-Insert Profile
- This process will update the AppUserProfile collection in the database
 */
var jsonProfileTemplate = cat('./scripts/data/ProfileTemplate.json');
var tempFile = cat('./temp.json');
var profileData = [];
var profileTemplate = [];
var dbUser = db.getSiblingDB('dmlesUser');
var intProfilesAdded = 0;
var intProfilesUpdated = 0;
var updatedBy = 'User Profile script';
var date = new Date();
var month = date.getMonth();
var day = date.getDate();
var year = date.getFullYear();
var currentDate = formatDate(date);
var profileExpirationDate = formatDate(new Date(year + 5, month, day)); // Set profile expiration date to expire 5 years later from today's date

function formatDate(date) {
	try {
		var strDate = new Date(date).toISOString().replace('T',' ');
		return ISODate(strDate);
	}
	catch (err) {
		print(err);
		return '';
	}
}
function formatData(data,firstName,lastName,email,pkiDn) {
	if (!isNullOrUndefined(data._id)) {
		data._id = ObjectId(data._id.$oid);
	}
	if (!isNullOrUndefined(data._metadata.createdDate)) {
		data._metadata.createdDate = formatDate(data._metadata.createdDate.$date);
	}
	if (!isNullOrUndefined(data._metadata.createdMillis)) {
		data._metadata.createdMillis = NumberLong(data._metadata.createdMillis.$numberLong);
	}
	if (!isNullOrUndefined(data._metadata.modifiedDate)) {
		data._metadata.modifiedDate = formatDate(data._metadata.modifiedDate.$date);
	}
	if (!isNullOrUndefined(data._metadata.modifiedMillis)) {
		data._metadata.modifiedMillis = NumberLong(data._metadata.modifiedMillis.$numberLong);
	}
	if (!isNullOrUndefined(data.createdDate)) {
		data.createdDate = formatDate(data.createdDate.$date);
	}
	if (!isNullOrUndefined(data.lastLoginDate)) {
		data.lastLoginDate = currentDate;
	}
	if (!isNullOrUndefined(data.invitation.acceptedDate)) {
		data.invitation.acceptedDate = formatDate(data.invitation.acceptedDate.$date);
	}
	if (!isNullOrUndefined(data.invitation.expirationDate)) {
		data.invitation.expirationDate = formatDate(data.invitation.expirationDate.$date);
	}
	if (!isNullOrUndefined(data.invitation.sentDate)) {
		data.invitation.sentDate = formatDate(data.invitation.sentDate.$date);
	}
	if (!isNullOrUndefined(data.modifiedDate)) {
		data.modifiedDate = formatDate(data.modifiedDate.$date);
	}
	if (!isNullOrUndefined(data.modifiedMillis)) {
		data.modifiedMillis = NumberLong(data.modifiedMillis.$numberLong);
	}
	if (!isNullOrUndefined(data.previousLoginDate)) {
		data.previousLoginDate = currentDate;
	}
	if (!isNullOrUndefined(data.profileExpirationDate)) {
		data.profileExpirationDate = profileExpirationDate;
	}
	if (!isNullOrUndefined(data.updatedBy)) {
		data.updatedBy = updatedBy;
	}
	if (!isNullOrUndefined(data.updatedDate)) {
		data.updatedDate = currentDate;
	}
	if (!isNullOrUndefined(data.userProfileStatus)) {
		data.userProfileStatus = 'ACTIVE';
	}
	/*  Replace values for Single Profile  */
	if (!isNullOrUndefined(data.firstName)) {
		data.firstName = firstName;
	}
	if (!isNullOrUndefined(data.lastName)) {
		data.lastName = lastName;
	}
	if (!isNullOrUndefined(data.fullName)) {
		data.fullName = lastName + ", " + firstName;
	}
	if (!isNullOrUndefined(data.email)) {
		data.email = email;
	}
	if (!isNullOrUndefined(data.pkiDn)) {
		data.pkiDn = pkiDn;
	}
}
function isNullOrUndefined(data) {
	var isNullOrUndefined = true;
	if (data !== null && data !== undefined) {
		isNullOrUndefined = false;
	}
	return isNullOrUndefined;
}
function deleteUserProfileByID(id) {
	if (id !== null && id !== undefined) {
		dbUser.getCollection('AppUserProfile').remove({"_id" : id});
	}
}
function addUserProfile(data) {
	if (data !== null && data !== undefined) {
		dbUser.getCollection('AppUserProfile').insert(data);
	}
}
function getProfileByCriteria(firstName,lastName,profileName) {
	// Need to fix query
	// var getProfile = dbUser.getCollection('AppUserProfile').find({$and:[{"firstName" : firstName},{"lastName" : lastName},{"profileName" : profileName}]});
	return null;
}

try {
	profileTemplate = JSON.parse(jsonProfileTemplate);
	profileData = JSON.parse(tempFile);
	if (profileTemplate.length > 0) {
		for (var p = 0; p < profileTemplate.length; p++) {
			var userProfile = getProfileByCriteria(profileData[0].firstName,profileData[0].lastName,profileTemplate[p].profileName);
			if (!isNullOrUndefined(userProfile)) {
				formatData(userProfile,profileData[0].firstName,profileData[0].lastName,profileData[0].email,profileData[0].pkiDn);					
				// Update existing User Profile by deleting old profile and add back into MongoDB
				deleteUserProfileByID(userProfile._id);
				addUserProfile(userProfile);
				intProfilesUpdated++;
			} else {
				formatData(profileTemplate[p],profileData[0].firstName,profileData[0].lastName,profileData[0].email,profileData[0].pkiDn);
				// Add new User Profile with existing ID
				addUserProfile(profileTemplate[p]);
				intProfilesAdded++;
			}
		}
		print('Number of user profiles created: ' + intProfilesAdded);
		print('Number of user profiles updated: ' + intProfilesUpdated);
	} else {
		print('No data available!');
	}
	print('');
}
catch (err) {
	print(err);
	print('');
}