import {useEffect, useReducer} from "react";
import {useHistory} from "react-router";
import {URLs} from "../../../URLs";
import {logOut} from "../../../redux/actions";

export const ContainerAppointmentPage = ({userDetails, userInformation, setStoreUserInformation, children}) => {

  const history = useHistory();

  // Reducer
  const setAssistantPageState = (state, action) => {
    switch (action.type) {
      case "SETTING_INFORMATION_SUCCESS":
        return {...state, assistantInformation: action.assistantInformation};
      case "SETTING_INFORMATION_FAILED":
        return state;
      case "DELETE_ACCOUNT_SUCCESS":
        return state;
      case "DELETE_ACCOUNT_FAILED":
        return state;
      case "CHANGE_COMPONENT":
        return {...state, componentToShow: action.componentToShow};
      case "USER_INFORMATION_HAS_BEEN_EDIT_SUCCESS":
        return {...state, userInformationHasBeenEdit: !state.userInformationHasBeenEdit};
      case "USER_INFORMATION_HAS_BEEN_EDIT_FAILED":
        return state;
      default:
        return state;
    }
  };

  const initialState = {
    apoointmenttInformation: {
      assistantUUID: null,
      firstName: null,
      lastName: null,
      email: null,
      photoUrl: null
    },
    userInformationHasBeenEdit: false,
    componentToShow: 0
  };

  const [appointmentPageState, dispatchAppointmentPageState] = useReducer(setAppointmentPageState, initialState);

  // Tab change
  const onClickChangeTabPanel = (event, newValue) => {
    dispatchAppointmentPageState({type: "CHANGE_COMPONENT", componentToShow: newValue});
  };

  // Delete account
  const fetchForDeleteAccount = async () => {
    try {
      const init = {
        method: 'DELETE',
        headers: {
          'Authorization': localStorage.token,
          'Content-Type': 'application/json'
        }
      };
      await fetch(URLs.DELETE_APPOINTMENT(userDetails.uuid), init);
      dispatchAppointmentPageState({type: "DELETE_ACCOUNT_SUCCESS"});
      logOut(history);
    } catch (e) {
      dispatchAppointmentPageState({type: "DELETE_ACCOUNT_FAILED"});
    }
  };

  // Edit user info
  const fetchForChangeUserInformation = async (newUserInformation) => {
    try {
      const body = JSON.stringify({
        firstName: newUserInformation.firstName,
        lastName: newUserInformation.lastName,
        email: newUserInformation.email,
        photoUrl: newUserInformation.photoUrl
      });
      const init = {
        method: 'PATCH',
        body: body,
        headers: {
          'Authorization': localStorage.token,
          'Content-Type': 'application/json'
        }
      };
      await fetch(URLs.CHANGE_APPOINTMENT_INFORMATION(userDetails.uuid), init);
      dispatchAppointmentPageState({type: "USER_INFORMATION_HAS_BEEN_EDIT_SUCCESS"});
    } catch (e) {
      dispatchAppointmentPageState({type: "USER_INFORMATION_HAS_BEEN_EDIT_FAILED"});
    }
  };

  // Fetch assistant info on mount
  useEffect(() => {
    const fetchForAppointmentInformation = async () => {
      try {
        const init = {
          method: 'GET',
          headers: {'Authorization': localStorage.token}
        };
        const response = await fetch(URLs.GET_APPOINTMENT_INFORMATION(userDetails.uuid), init);
        const result = await response.json();
        setStoreUserInformation(result);
        dispatchAppointmentPageState({type: "SETTING_INFORMATION_SUCCESS", appointmentInformation: result});
      } catch (e) {
        dispatchAppointmentPageState({type: "SETTING_INFORMATION_FAILED"});
      }
    };

    if (userDetails?.uuid) {
      fetchForAppointmentInformation();
    }
  }, [userDetails.uuid, setStoreUserInformation]);

  return children({
    assistantPageState,
    userInformation,
    onClickChangeTabPanel,
    fetchForChangeUserInformation,
    fetchForDeleteAccount
  });
};
