const info = (
  state = {
    userDetails: {
      uuid: "empty",
      role: "empty",
    },
    userInformation: {
      doctorUUID: "empty",
      firstName: "empty",
      lastName: "empty",
      photoUrl: "empty",
      licence: "empty",
      calendars: "empty",
      specializations: "empty",
      medicalUnits: "empty",
    },
  },
  action
) => {
  switch (action.type) {
    case "SET_USER_DETAILS":
      return {
        userDetails: {
          uuid: action.userDetails.uuid,
          role: action.userDetails.role,
        },
        userInformation: state.userInformation,
      };

    case "SET_DOCTOR_INFORMATION":
      return {
        userDetails: state.userDetails,
        userInformation: {
          doctoruuid: action.userInformation.doctoruuid,
          firstName: action.userInformation.firstName,
          lastName: action.userInformation.lastName,
          photoUrl: action.userInformation.photoUrl,
          licence: action.userInformation.licence,
          calendars: action.userInformation.calendars,
          specializations: action.userInformation.specializations,
          medicalUnits: action.userInformation.medicalUnits,
        },
      };

    case "SET_PATIENT_INFORMATION":
      return {
        userDetails: state.userDetails,
        userInformation: {
          patientuuid: action.userInformation.patientuuid,
          firstName: action.userInformation.firstName,
          lastName: action.userInformation.lastName,
          pesel: action.userInformation.pesel,
          photoUrl: action.userInformation.photoUrl,
          visits: action.userInformation.visits,
        },
      };

    case 'SET_ASSISTANT_INFORMATION':
    return {
        userDetails: state.userDetails,
        userInformation: {
            assistantUUID: action.userInformation.assistantUUID,
            firstName: action.userInformation.firstName,
            lastName: action.userInformation.lastName,
            email: action.userInformation.email,
            photoUrl: action.userInformation.photoUrl,
            // add other assistant fields as needed
        }
    };

    default:
      return state;
  }
};

export default info;
